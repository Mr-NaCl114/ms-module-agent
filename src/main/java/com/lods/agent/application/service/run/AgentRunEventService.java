package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.application.model.run.RunEventReplayQuery;
import com.lods.agent.application.model.run.RunEventResult;

import com.fasterxml.jackson.core.type.TypeReference;
import com.lods.agent.application.assembler.RunEventAssembler;
import com.lods.agent.application.support.AgentJsonCodec;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.run.AgentRunEventDomainService;
import com.lods.agent.domain.model.run.RunEventCursorQuery;
import com.lods.agent.domain.model.run.RunEventSequenceCommand;
import com.lods.agent.domain.model.run.SaveAgentRunEventCommand;
import com.lods.agent.application.port.RunEventStreamPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 任务事件序号分配、持久化和提交后发布。
 * 核心跳转：{@link AgentExecutionOrchestrator} -> {@link AgentRunEventService} -> {@link AgentRunEventDomainService}。
 */
@Service
@RequiredArgsConstructor
public class AgentRunEventService {

    private static final int SCHEMA_VERSION = 1;
    private final AgentRunDomainService runDomainService;
    private final AgentRunEventDomainService eventDomainService;
    private final AgentJsonCodec jsonCodec;
    private final RunEventStreamPort eventStream;
    private final RunEventAssembler assembler;
    private final Clock clock;
    private final Map<String, Object> eventLocks = new ConcurrentHashMap<>();

    @Transactional
    public RunEventResult append(AppendRunEventCommand command) {
        String runId = command.getRunId();
        synchronized (eventLocks.computeIfAbsent(runId, ignored -> new Object())) {
            AgentRun run = runDomainService.findById(runId);
            if (run == null) {
                throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
            }
            long seq = (run.getLastEventSeq() == null ? 0L : run.getLastEventSeq()) + 1;
            LocalDateTime now = LocalDateTime.now(clock);
            if (runDomainService.advanceEventSeq(
                    new RunEventSequenceCommand(runId, seq - 1, seq, now)) != 1) {
                throw new AgentException(AgentErrorCode.EVENT_SEQUENCE_CONFLICT);
            }
            AgentRunEvent event = new AgentRunEvent();
            event.setEventId(UUID.randomUUID().toString());
            event.setRunId(runId);
            event.setSeq(seq);
            event.setType(command.getType().code());
            event.setPayloadJson(jsonCodec.write(command.getData(), AgentErrorCode.EVENT_SERIALIZATION_FAILED));
            event.setCreatedAt(now);
            eventDomainService.save(new SaveAgentRunEventCommand(event));
            RunEventResult result = toResult(run, event, command.getData());
            publishAfterCommit(result);
            return result;
        }
    }

    public List<RunEventResult> replay(RunEventReplayQuery query) {
        AgentRun run = runDomainService.findById(query.getRunId());
        if (run == null) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        return eventDomainService.findAfter(
                        new RunEventCursorQuery(run.getId(), query.getAfterSeq())).stream()
                .map(event -> toResult(run, event, readJson(event.getPayloadJson())))
                .toList();
    }

    private RunEventResult toResult(AgentRun run, AgentRunEvent event, Map<String, Object> data) {
        RunEventResult result = assembler.toResult(event);
        result.setSessionId(run.getSessionId());
        result.setTurnId(run.getTurnId());
        result.setRunId(run.getId());
        result.setType(AgentEventType.fromCode(event.getType()));
        result.setSchemaVersion(SCHEMA_VERSION);
        result.setOccurredAt(event.getCreatedAt().toInstant(ZoneOffset.UTC));
        result.setData(data);
        return result;
    }

    private void publishAfterCommit(RunEventResult event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eventStream.publish(event);
                }
            });
        } else {
            eventStream.publish(event);
        }
    }

    private Map<String, Object> readJson(String value) {
        return jsonCodec.read(value, new TypeReference<>() {
        }, AgentErrorCode.EVENT_SERIALIZATION_FAILED);
    }
}
