package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.AgentDefinitionResult;
import com.lods.agent.application.model.run.AgentRunFinalizationCommand;
import com.lods.agent.application.model.run.AgentRunProgressCommand;
import com.lods.agent.application.model.run.AgentRunStartCommand;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.port.AgentDefinitionPort;
import com.lods.agent.core.engine.AgentExecutionEngine;
import com.lods.agent.core.engine.CompletionPolicy;
import com.lods.agent.core.model.engine.AgentExecutionCommand;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionStatus;
import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.port.AgentEventSink;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunClaimCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

class AgentRunExecutorTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-26T08:00:00Z"), ZoneOffset.UTC);

    @Test
    void assignsUniqueSseIdsWhileCoalescingPersistedText() {
        FixedRunDomainService runDomainService = new FixedRunDomainService();
        RecordingEventApplicationService eventService =
                new RecordingEventApplicationService();
        RecordingRunTransactionService runTransactionService =
                new RecordingRunTransactionService();
        AgentRunExecutor executor = new AgentRunExecutor(
                runDomainService,
                new FixedTurnDomainService(),
                new FixedSessionDomainService(),
                definitionPort(),
                new FixedExecutionEngine(),
                eventService,
                runTransactionService,
                CLOCK);

        executor.execute("run-1");

        assertThat(runTransactionService.persisted)
                .extracting(command -> command.getEvent().getSeq())
                .containsExactly(4L, 5L);
        assertThat(runTransactionService.persisted.get(0)
                .getEvent().getPayload().getDelta()).isEqualTo("你好");

        List<RunEventResult> liveDeltas = eventService.published.stream()
                .filter(event -> event.getType() == RunEventType.MODEL_TEXT_DELTA)
                .toList();
        assertThat(liveDeltas).extracting(RunEventResult::getSeq)
                .containsExactly(2L, 3L);
        assertThat(liveDeltas).extracting(event -> event.getData().get("delta"))
                .containsExactly("你", "好");
    }

    private AgentDefinitionPort definitionPort() {
        return agentCode -> AgentDefinitionResult.builder()
                .agentCode(agentCode)
                .systemPrompt("system")
                .toolPrompt("")
                .build();
    }

    private static RunEventResult eventResult(Long seq, RunEventType type) {
        return RunEventResult.builder()
                .runId("run-1")
                .seq(seq)
                .type(type)
                .data(Map.of())
                .build();
    }

    private static final class FixedRunDomainService extends AgentRunDomainService {

        private FixedRunDomainService() {
            super(null, CLOCK);
        }

        @Override
        public AgentRun requireById(String runId) {
            return AgentRun.builder()
                    .id(runId)
                    .sessionId("session-1")
                    .turnId("turn-1")
                    .state(RunState.ACCEPTED)
                    .build();
        }

        @Override
        public void claim(AgentRunClaimCommand command) {
        }
    }

    private static final class FixedTurnDomainService extends AgentTurnDomainService {

        private FixedTurnDomainService() {
            super(null, CLOCK);
        }

        @Override
        public Optional<AgentTurn> findById(String turnId) {
            return Optional.of(AgentTurn.builder()
                    .id(turnId)
                    .sessionId("session-1")
                    .content("hello")
                    .build());
        }
    }

    private static final class FixedSessionDomainService extends AgentSessionDomainService {

        private FixedSessionDomainService() {
            super(null, CLOCK);
        }

        @Override
        public AgentSession requireById(String sessionId) {
            return AgentSession.builder()
                    .id(sessionId)
                    .agentCode("math-assistant")
                    .build();
        }
    }

    private static final class FixedExecutionEngine extends AgentExecutionEngine {

        private FixedExecutionEngine() {
            super(null, new CompletionPolicy(), CLOCK);
        }

        @Override
        public AgentExecutionOutcome execute(AgentExecutionCommand command) {
            AgentEventSink sink = command.getEventSink();
            Instant occurredAt = CLOCK.instant();
            sink.emit(AgentCoreEvent.builder()
                    .runId("run-1")
                    .type(AgentCoreEventType.MODEL_TEXT_DELTA)
                    .occurredAt(occurredAt)
                    .delta("你")
                    .build());
            sink.emit(AgentCoreEvent.builder()
                    .runId("run-1")
                    .type(AgentCoreEventType.MODEL_TEXT_DELTA)
                    .occurredAt(occurredAt)
                    .delta("好")
                    .build());
            sink.emit(AgentCoreEvent.builder()
                    .runId("run-1")
                    .type(AgentCoreEventType.MODEL_COMPLETED)
                    .occurredAt(occurredAt)
                    .finalText("你好")
                    .build());
            return AgentExecutionOutcome.builder()
                    .status(AgentExecutionStatus.COMPLETED)
                    .finalText("你好")
                    .build();
        }
    }

    private static final class RecordingEventApplicationService
            extends AgentRunEventApplicationService {

        private final List<RunEventResult> published = new ArrayList<>();
        private final AtomicLong nextSeq = new AtomicLong(2L);

        private RecordingEventApplicationService() {
            super(null, null, null, null, null);
        }

        @Override
        public void publish(RunEventResult result) {
            published.add(result);
        }

        @Override
        public long nextSequence(String runId) {
            return nextSeq.getAndIncrement();
        }
    }

    private static final class RecordingRunTransactionService
            extends AgentRunTransactionService {

        private final List<AgentRunProgressCommand> persisted = new ArrayList<>();

        private RecordingRunTransactionService() {
            super(null, null, null, null, null);
        }

        @Override
        public RunEventResult start(AgentRunStartCommand command) {
            return eventResult(1L, RunEventType.RUN_STARTED);
        }

        @Override
        public RunEventResult progress(AgentRunProgressCommand command) {
            persisted.add(command);
            return eventResult(
                    command.getEvent().getSeq(),
                    command.getEvent().getType());
        }

        @Override
        public RunEventResult finalizeRun(AgentRunFinalizationCommand command) {
            return eventResult(6L, RunEventType.RUN_COMPLETED);
        }
    }
}
