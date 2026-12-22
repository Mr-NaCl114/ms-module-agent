package com.lods.agent.interfaces.sse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;
import com.lods.agent.application.service.run.AgentRunEventService;
import com.lods.agent.application.service.run.AgentRunQueryService;
import com.lods.agent.application.model.run.RunEventReplayQuery;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventStreamQuery;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.port.RunEventStreamPort;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.interfaces.assembler.RunInterfaceAssembler;
import com.lods.agent.interfaces.model.run.RunStreamInput;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 任务事件 SSE 回放、断点续传和实时订阅。
 * 核心跳转：RunController -> {@link RunSseService} -> {@link AgentRunEventService}。
 */
@Service
@RequiredArgsConstructor
public class RunSseService {

    private final AgentRunQueryService runQueryService;
    private final AgentRunEventService eventService;
    private final RunEventStreamPort eventStream;
    private final ObjectMapper objectMapper;
    private final RunInterfaceAssembler assembler;

    public SseEmitter subscribe(RunStreamInput input) {
        RunEventStreamQuery query = assembler.toEventQuery(input);
        RunResult run = runQueryService.requireOwned(
                new RunQuery(query.getUserId(), query.getRunId()));
        SseEmitter emitter = new SseEmitter(0L);
        java.util.concurrent.atomic.AtomicReference<Runnable> unsubscribe =
                new java.util.concurrent.atomic.AtomicReference<>(() -> {
                });
        emitter.onCompletion(() -> unsubscribe.get().run());
        emitter.onTimeout(() -> unsubscribe.get().run());
        emitter.onError(error -> unsubscribe.get().run());
        unsubscribe.set(eventStream.subscribe(new RunEventSubscriptionCommand(
                query.getRunId(), () -> replay(run, query.getAfterSeq()),
                event -> send(emitter, event))));
        if (run.getStatus().terminal()) {
            emitter.complete();
        }
        return emitter;
    }

    private List<RunEventResult> replay(RunResult run, long afterSeq) {
        List<RunEventResult> replay = eventService.replay(
                new RunEventReplayQuery(run.getId(), afterSeq));
        if (!replay.isEmpty() && replay.getFirst().getSeq() > afterSeq + 1) {
            RunEventResult reset = new RunEventResult(
                    UUID.randomUUID().toString(),
                    afterSeq,
                    run.getSessionId(),
                    run.getTurnId(),
                    run.getId(),
                    AgentEventType.STREAM_RESET,
                    1,
                    Instant.now(),
                    Map.of(
                            "status", run.getStatus(),
                            "version", run.getVersion(),
                            "nextSeq", replay.getFirst().getSeq()));
            java.util.ArrayList<RunEventResult> result = new java.util.ArrayList<>(replay.size() + 1);
            result.add(reset);
            result.addAll(replay);
            return List.copyOf(result);
        }
        return List.copyOf(replay);
    }

    private void send(SseEmitter emitter, RunEventResult event) {
        try {
            SseEmitter.SseEventBuilder builder = SseEmitter.event().name(event.getType().code());
            if (event.getSeq() != null) {
                builder.id(String.valueOf(event.getSeq()));
            }
            builder.data(objectMapper.writeValueAsString(assembler.toView(event)));
            emitter.send(builder);
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.INTERNAL_ERROR, ex);
        }
    }
}
