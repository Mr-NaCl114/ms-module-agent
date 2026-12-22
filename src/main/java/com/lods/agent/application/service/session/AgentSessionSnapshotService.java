package com.lods.agent.application.service.session;

import com.lods.agent.application.model.session.ActiveRunSnapshotResult;
import com.lods.agent.application.model.session.MessageDeltaQuery;
import com.lods.agent.application.model.session.MessageDeltaResult;
import com.lods.agent.application.model.session.MessageResult;
import com.lods.agent.application.model.session.SessionQuery;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.session.SessionSnapshotQuery;
import com.lods.agent.application.model.session.SessionSnapshotResult;
import com.lods.agent.application.model.session.ToolActivityResult;

import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.domain.model.session.MessageRole;
import com.lods.agent.domain.model.session.MessageSync;
import com.lods.agent.domain.model.run.ToolActivityStatus;
import com.lods.agent.application.service.approval.ApprovalService;
import com.lods.agent.application.model.approval.ApprovalResult;
import com.lods.agent.application.model.run.RunEventReplayQuery;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.service.run.AgentRunEventService;
import com.lods.agent.application.service.run.AgentRunQueryService;
import com.lods.agent.domain.service.session.AgentMessageSyncDomainService;
import com.lods.agent.domain.model.session.MessageSyncQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Session 首次快照与后续消息增量编排。
 * 核心跳转：SessionController -> {@link AgentSessionSnapshotService} -> 消息与 Run 查询。
 */
@Service
@RequiredArgsConstructor
public class AgentSessionSnapshotService {

    private final AgentSessionService sessionService;
    private final AgentMessageSyncDomainService messageDomainService;
    private final AgentRunQueryService runQueryService;
    private final AgentRunEventService eventService;
    private final ApprovalService approvalService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SessionSnapshotResult snapshot(SessionSnapshotQuery query) {
        SessionResult session = sessionService.requireOwned(
                new SessionQuery(query.getUserId(), query.getSessionId()));
        long cursor = messageDomainService.currentCursor(query.getSessionId());
        List<MessageResult> messages = messageDomainService.findAfter(
                        new MessageSyncQuery(query.getSessionId(), 0)).stream()
                .map(this::toMessage)
                .toList();
        ActiveRunSnapshotResult activeRun = snapshotActiveRun(query.getUserId(), session);
        return SessionSnapshotResult.builder()
                .session(sessionService.get(new SessionQuery(query.getUserId(), query.getSessionId())))
                .messageCursor(cursor)
                .messages(messages)
                .activeRun(activeRun)
                .build();
    }

    public MessageDeltaResult delta(MessageDeltaQuery query) {
        String sessionId = query.getSessionId();
        long afterSeq = query.getAfterSeq();
        sessionService.requireOwned(new SessionQuery(query.getUserId(), sessionId));
        if (afterSeq < 0) {
            return MessageDeltaResult.builder()
                    .fromSeq(afterSeq)
                    .nextCursor(0L)
                    .resetRequired(true)
                    .messages(List.of())
                    .build();
        }
        long nextCursor = messageDomainService.currentCursor(sessionId);
        if (afterSeq > nextCursor) {
            return MessageDeltaResult.builder()
                    .fromSeq(afterSeq)
                    .nextCursor(nextCursor)
                    .resetRequired(true)
                    .messages(List.of())
                    .build();
        }
        List<MessageResult> messages = messageDomainService.findAfter(
                        new MessageSyncQuery(sessionId, afterSeq)).stream()
                .map(this::toMessage)
                .toList();
        return MessageDeltaResult.builder()
                .fromSeq(afterSeq)
                .nextCursor(nextCursor)
                .resetRequired(false)
                .messages(messages)
                .build();
    }

    private ActiveRunSnapshotResult snapshotActiveRun(Long userId, SessionResult session) {
        String activeRunId = session.getActiveRunId();
        if (activeRunId == null || activeRunId.isBlank()) {
            return null;
        }
        RunResult run = runQueryService.requireOwned(new RunQuery(userId, activeRunId));
        List<RunEventResult> events = eventService.replay(
                new RunEventReplayQuery(activeRunId, 0));
        StringBuilder draft = new StringBuilder();
        Map<String, ToolActivityResult> tools = new LinkedHashMap<>();
        for (RunEventResult event : events) {
            if (event.getType() == AgentEventType.MODEL_DELTA) {
                Object text = event.getData().get("text");
                if (text instanceof String value) {
                    draft.append(value);
                }
            } else if (event.getType() == AgentEventType.TOOL_REQUESTED) {
                appendRequestedTools(tools, event.getData());
            } else if (event.getType() == AgentEventType.TOOL_COMPLETED) {
                completeTools(tools, event.getData());
            }
        }
        return ActiveRunSnapshotResult.builder()
                .run(runQueryService.get(new RunQuery(userId, activeRunId)))
                .eventCursor(run.getLastEventSeq())
                .assistantDraft(draft.toString())
                .toolActivities(List.copyOf(tools.values()))
                .pendingActions(approvalService.findPending(activeRunId))
                .build();
    }

    private MessageResult toMessage(MessageSync row) {
        return MessageResult.builder()
                .seq(row.getSeq())
                .eventId(row.getEventId())
                .role(MessageRole.valueOf(row.getMessageType()))
                .content(row.getContent() == null ? "" : row.getContent())
                .synthetic(Boolean.TRUE.equals(row.getSynthetic()))
                .occurredAt(row.getOccurredAt().toInstant(ZoneOffset.UTC))
                .build();
    }

    private void appendRequestedTools(Map<String, ToolActivityResult> tools, Map<String, Object> data) {
        Object rawCalls = data.get("calls");
        if (!(rawCalls instanceof List<?> calls)) {
            return;
        }
        for (Object rawCall : calls) {
            if (!(rawCall instanceof Map<?, ?> call)) {
                continue;
            }
            String id = String.valueOf(call.get("id"));
            String name = call.get("name") == null ? "" : String.valueOf(call.get("name"));
            tools.put(id, ToolActivityResult.builder()
                    .callId(id)
                    .name(name)
                    .status(ToolActivityStatus.RUNNING)
                    .build());
        }
    }

    private void completeTools(Map<String, ToolActivityResult> tools, Map<String, Object> data) {
        Object rawResults = data.get("results");
        if (!(rawResults instanceof List<?> results)) {
            return;
        }
        for (Object rawResult : results) {
            if (!(rawResult instanceof Map<?, ?> result)) {
                continue;
            }
            String id = String.valueOf(result.get("id"));
            ToolActivityResult current = tools.computeIfAbsent(
                    id,
                    key -> ToolActivityResult.builder().callId(key).name("").build());
            current.setStatus(ToolActivityStatus.COMPLETED);
        }
    }
}
