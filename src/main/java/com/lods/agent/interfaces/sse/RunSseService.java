package com.lods.agent.interfaces.sse;

import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventStreamQuery;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.service.run.AgentRunEventApplicationService;
import com.lods.agent.application.service.run.AgentRunQueryService;
import com.lods.agent.interfaces.assembler.InterfaceAssembler;
import com.lods.agent.interfaces.model.run.RunAccessInput;
import com.lods.agent.interfaces.model.run.RunEventView;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * SSE 流投影服务：回放持久事件、跟随实时事件、发送心跳并在终态关闭连接。
 */
@Service
@RequiredArgsConstructor
public class RunSseService {

    private static final Logger log = LoggerFactory.getLogger(RunSseService.class);
    private static final Duration EMITTER_TIMEOUT = Duration.ofHours(2);

    private final AgentRunEventApplicationService eventApplicationService;
    private final AgentRunQueryService runQueryService;
    private final InterfaceAssembler assembler;
    private final AgentSseProperties sseProperties;
    private final ScheduledExecutorService heartbeatExecutor =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "agent-sse-heartbeat");
                thread.setDaemon(true);
                return thread;
            });

    public SseEmitter open(RunAccessInput input) {
        SseEmitter emitter = new SseEmitter(EMITTER_TIMEOUT.toMillis());
        AtomicBoolean terminalSent = new AtomicBoolean(false);
        AtomicReference<AutoCloseable> subscriptionRef = new AtomicReference<>(() -> {
        });
        long heartbeatMillis = Math.max(
                1000L,
                sseProperties.sseHeartbeatInterval().toMillis());
        ScheduledFuture<?> heartbeat = heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (terminalSent.get()) {
                return;
            }
            try {
                emitter.send(SseEmitter.event().comment("heartbeat"));
            } catch (IOException | IllegalStateException exception) {
                closeQuietly(subscriptionRef.get());
            }
        }, heartbeatMillis, heartbeatMillis, TimeUnit.MILLISECONDS);

        Runnable cleanup = () -> {
            heartbeat.cancel(true);
            closeQuietly(subscriptionRef.get());
        };
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ignored -> cleanup.run());

        AutoCloseable subscription = eventApplicationService.subscribe(
                RunEventStreamQuery.builder()
                        .runId(input.getRunId())
                        .ownerUserId(input.getUserId())
                        .afterSeq(input.getAfterSeq())
                        .build(),
                event -> sendEvent(emitter, event, terminalSent, subscriptionRef, cleanup));
        subscriptionRef.set(subscription);
        if (terminalSent.get()) {
            cleanup.run();
        }

        RunResult run = runQueryService.get(RunQuery.builder()
                .runId(input.getRunId())
                .ownerUserId(input.getUserId())
                .build());
        if (isTerminal(run.getState())
                && run.getLastEventSeq() <= input.getAfterSeq()) {
            cleanup.run();
            emitter.complete();
        }
        return emitter;
    }

    private void sendEvent(
            SseEmitter emitter,
            RunEventResult event,
            AtomicBoolean terminalSent,
            AtomicReference<AutoCloseable> subscriptionRef,
            Runnable cleanup) {
        RunEventView view = assembler.toRunEventView(event);
        try {
            emitter.send(SseEmitter.event()
                    .id(String.valueOf(event.getSeq()))
                    .name(event.getType().name())
                    .data(view, MediaType.APPLICATION_JSON));
            if (isTerminalEvent(event.getType())) {
                terminalSent.set(true);
                closeQuietly(subscriptionRef.get());
                cleanup.run();
                emitter.complete();
            }
        } catch (IOException | IllegalStateException exception) {
            log.debug("Agent SSE client disconnected for run {}", event.getRunId());
            terminalSent.set(true);
            cleanup.run();
        }
    }

    private boolean isTerminalEvent(RunEventType type) {
        return type == RunEventType.RUN_COMPLETED || type == RunEventType.RUN_FAILED;
    }

    private boolean isTerminal(RunState state) {
        return state == RunState.COMPLETED
                || state == RunState.FAILED
                || state == RunState.CANCELLED
                || state == RunState.INTERRUPTED;
    }

    private void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception ignored) {
            // 关闭订阅失败不覆盖已发送的 SSE 终态。
        }
    }
}
