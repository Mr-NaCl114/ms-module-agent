package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.repo.mapper.AgentMemorySessionMapper;
import com.lods.agent.infrastructure.model.memory.AgentMemoryEventInsert;
import com.lods.agent.infrastructure.model.memory.AgentMemoryEventRow;
import com.lods.agent.infrastructure.model.memory.AgentMemorySessionRow;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.EventQuery;
import org.springframework.ai.session.EventType;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionAttributes;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.support.SessionEventCodec;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Spring AI 会话仓储的 Agent MySQL 实现。
 * 核心跳转：{@link SessionRepository} -> AgentMemorySessionMapper -> ms_agent_memory_session*。
 */
@Repository
@RequiredArgsConstructor
public class AgentMemorySessionRepository implements SessionRepository {

    static final int MAX_IN_LIST_SIZE = 1000;
    static final int MAX_INDEXED_VALUE_LENGTH = 512;
    private static final Set<String> INDEXED_ATTRIBUTES = Set.of(SessionAttributes.PRINCIPAL_NAME);

    private final AgentMemorySessionMapper mapper;
    private final SessionEventCodec codec = new SessionEventCodec();

    @Override
    @Transactional
    public Session save(Session session) {
        Assert.notNull(session, "session must not be null");
        mapper.upsertSession(session.id(), toUtc(session.createdAt()), toUtc(session.expiresAt()),
                codec.toJson(session.metadata()));
        mapper.deleteSessionIndex(session.id());
        insertIndexRows(session);
        Session saved = findById(session.id());
        return Objects.requireNonNull(saved, () -> "Session vanished after save: " + session.id());
    }

    @Override
    @Transactional
    public boolean saveIfAbsent(Session session) {
        Assert.notNull(session, "session must not be null");
        int inserted;
        try {
            inserted = mapper.insertSessionIfAbsent(session.id(), toUtc(session.createdAt()),
                    toUtc(session.expiresAt()), codec.toJson(session.metadata()));
        }
        catch (DuplicateKeyException ex) {
            return false;
        }
        if (inserted != 1) {
            return false;
        }
        insertIndexRows(session);
        return true;
    }

    @Override
    public Session findById(String sessionId) {
        Assert.hasText(sessionId, "sessionId must not be null or empty");
        AgentMemorySessionRow row = mapper.selectSessionById(sessionId);
        return row == null ? null : toSession(row);
    }

    @Override
    public List<Session> findByMetadata(String name, String value) {
        Assert.hasText(name, "name must not be null or empty");
        Assert.notNull(value, "value must not be null");
        return mapper.selectSessionsByIndex(name, indexValue(value)).stream()
                .map(this::toSession)
                .filter(session -> value.equals(String.valueOf(session.metadata().get(name))))
                .toList();
    }

    @Override
    public int deleteExpiredSessions(Instant before) {
        Assert.notNull(before, "before must not be null");
        LocalDateTime cutoff = toUtc(before);
        int deleted = 0;
        for (String sessionId : mapper.selectExpiredSessionIds(cutoff)) {
            deleted += mapper.deleteSessionIfExpired(sessionId, cutoff);
        }
        return deleted;
    }

    @Override
    @Transactional
    public void delete(String sessionId) {
        Assert.hasText(sessionId, "sessionId must not be null or empty");
        mapper.deleteSession(sessionId);
    }

    @Override
    @Transactional
    public void appendEvent(SessionEvent event) {
        Assert.notNull(event, "event must not be null");
        String sessionId = event.getSessionId();
        try {
            int updated = mapper.incrementEventVersion(sessionId);
            if (updated == 0) {
                throw new AgentException(AgentErrorCode.SESSION_RECORD_MISSING);
            }
            String owner = mapper.selectEventOwner(event.getId());
            if (owner != null) {
                if (!sessionId.equals(owner)) {
                    throw new AgentException(AgentErrorCode.EVENT_SEQUENCE_CONFLICT);
                }
                mapper.decrementEventVersion(sessionId);
                return;
            }
            mapper.insertEvent(toInsert(event));
        }
        catch (DuplicateKeyException ex) {
            String owner = mapper.selectEventOwner(event.getId());
            if (owner != null && !sessionId.equals(owner)) {
                throw new AgentException(AgentErrorCode.EVENT_SEQUENCE_CONFLICT, ex);
            }
            throw ex;
        }
    }

    @Override
    @Transactional
    public boolean appendEvents(String sessionId, List<SessionEvent> events, long expectedVersion) {
        Assert.hasText(sessionId, "sessionId must not be null or empty");
        Assert.notEmpty(events, "events must not be null or empty");
        Set<String> eventIds = new HashSet<>();
        for (SessionEvent event : events) {
            Assert.isTrue(sessionId.equals(event.getSessionId()),
                    () -> "Event '" + event.getId() + "' belongs to another session");
            Assert.isTrue(eventIds.add(event.getId()),
                    () -> "Event id '" + event.getId() + "' appears twice in the batch");
        }

        int updated = mapper.casIncrementEventVersion(sessionId, expectedVersion);
        if (updated == 0) {
            if (mapper.selectEventVersion(sessionId) == null) {
                throw new AgentException(AgentErrorCode.SESSION_RECORD_MISSING);
            }
            return false;
        }

        List<String> ids = events.stream().map(SessionEvent::getId).toList();
        for (List<String> chunk : chunks(ids)) {
            List<String> taken = mapper.selectEventIds(chunk);
            if (!taken.isEmpty()) {
                throw new AgentException(AgentErrorCode.EVENT_SEQUENCE_CONFLICT);
            }
        }
        mapper.insertEvents(events.stream().map(this::toInsert).toList());
        return true;
    }

    @Override
    public long getEventVersion(String sessionId) {
        Assert.hasText(sessionId, "sessionId must not be null or empty");
        Long version = mapper.selectEventVersion(sessionId);
        return version == null ? 0L : version;
    }

    @Override
    public List<SessionEvent> findEvents(String sessionId, EventFilter filter) {
        Assert.hasText(sessionId, "sessionId must not be null or empty");
        Assert.notNull(filter, "filter must not be null");
        return filter.apply(mapper.selectEventsBySession(sessionId).stream()
                .map(this::toEvent)
                .toList());
    }

    @Override
    public List<SessionEvent> searchEvents(String sessionId, EventQuery query) {
        Assert.hasText(sessionId, "sessionId must not be null or empty");
        Assert.notNull(query, "query must not be null");
        return query.apply(mapper.selectEventsBySession(sessionId).stream()
                .map(this::toEvent)
                .toList());
    }

    private void insertIndexRows(Session session) {
        for (String name : INDEXED_ATTRIBUTES) {
            Object value = session.metadata().get(name);
            if (value != null) {
                mapper.insertSessionIndex(session.id(), name, indexValue(String.valueOf(value)));
            }
        }
    }

    private AgentMemoryEventInsert toInsert(SessionEvent event) {
        SessionEventCodec.EncodedEvent encoded = codec.encode(event);
        return new AgentMemoryEventInsert(event.getId(), event.getSessionId(), toUtc(event.getTimestamp()),
                encoded.type().name(), messageTypeName(encoded.messageType()), encoded.text(), encoded.payload(),
                event.isSynthetic(), codec.toJson(event.getMetadata()));
    }

    private SessionEvent toEvent(AgentMemoryEventRow row) {
        EventType eventType = row.getEventType() == null
                ? EventType.MESSAGE
                : EventType.of(row.getEventType());
        MessageType messageType = row.getMessageType() == null
                ? null
                : MessageType.valueOf(row.getMessageType());
        SessionEvent.Builder builder = codec.decode(new SessionEventCodec.EncodedEvent(eventType, messageType,
                row.getMessageContent(), row.getPayload()));
        Map<String, Object> metadata = new HashMap<>(codec.fromJsonMap(row.getMetadata()));
        if (Boolean.TRUE.equals(row.getSynthetic())) {
            metadata.put(SessionEvent.METADATA_SYNTHETIC, true);
        }
        return builder.id(row.getId())
                .sessionId(row.getSessionId())
                .timestamp(fromUtc(row.getTimestamp()))
                .metadata(metadata)
                .build();
    }

    private Session toSession(AgentMemorySessionRow row) {
        return Session.builder()
                .id(row.getId())
                .createdAt(fromUtc(row.getCreatedAt()))
                .expiresAt(row.getExpiresAt() == null ? null : fromUtc(row.getExpiresAt()))
                .metadata(new HashMap<>(codec.fromJsonMap(row.getMetadata())))
                .build();
    }

    private static List<List<String>> chunks(List<String> ids) {
        List<List<String>> chunks = new ArrayList<>();
        for (int from = 0; from < ids.size(); from += MAX_IN_LIST_SIZE) {
            chunks.add(ids.subList(from, Math.min(from + MAX_IN_LIST_SIZE, ids.size())));
        }
        return chunks;
    }

    private static String indexValue(String value) {
        if (value.length() <= MAX_INDEXED_VALUE_LENGTH) {
            return value;
        }
        int cut = Character.isHighSurrogate(value.charAt(MAX_INDEXED_VALUE_LENGTH - 1))
                ? MAX_INDEXED_VALUE_LENGTH - 1
                : MAX_INDEXED_VALUE_LENGTH;
        return value.substring(0, cut);
    }

    private static String messageTypeName(MessageType messageType) {
        return messageType == null ? null : messageType.name();
    }

    private static LocalDateTime toUtc(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private static Instant fromUtc(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }
}
