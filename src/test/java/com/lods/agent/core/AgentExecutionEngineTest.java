package com.lods.agent.core;

import com.lods.agent.core.engine.AgentExecutionEngine;
import com.lods.agent.core.engine.CompletionPolicy;
import com.lods.agent.core.model.engine.AgentExecutionCommand;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionStatus;
import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.core.port.AgentEventSink;
import com.lods.agent.core.port.AgentModelInvocationPort;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AgentExecutionEngineTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-24T10:20:30Z"), ZoneOffset.UTC);

    @Test
    void emitsLifecycleEventsAroundModelPort() {
        List<AgentCoreEvent> events = new ArrayList<>();
        AgentEventSink sink = events::add;
        AgentModelInvocationPort port = command -> AgentModelResponse.builder()
                .text("hello")
                .finishReason(AgentModelFinishReason.COMPLETED)
                .build();
        AgentExecutionEngine engine =
                new AgentExecutionEngine(port, new CompletionPolicy(), CLOCK);

        AgentExecutionOutcome outcome = engine.execute(command(sink));

        assertThat(outcome.getStatus()).isEqualTo(AgentExecutionStatus.COMPLETED);
        assertThat(events).extracting(AgentCoreEvent::getType)
                .containsExactly(AgentCoreEventType.MODEL_CALL_STARTED, AgentCoreEventType.MODEL_COMPLETED);
        assertThat(events).allSatisfy(event ->
                assertThat(event.getOccurredAt().getNano()).isZero());
    }

    @Test
    void turnsModelExceptionIntoStructuredFailure() {
        List<AgentCoreEvent> events = new ArrayList<>();
        AgentExecutionEngine engine = new AgentExecutionEngine(
                command -> {
                    throw new IllegalStateException("provider unavailable");
                },
                new CompletionPolicy(),
                CLOCK);

        AgentExecutionOutcome outcome = engine.execute(command(events::add));

        assertThat(outcome.getStatus()).isEqualTo(AgentExecutionStatus.FAILED);
        assertThat(outcome.getErrorCode()).isEqualTo("MODEL_CALL_FAILED");
        assertThat(outcome.getErrorMessage()).contains("provider unavailable");
        assertThat(events).extracting(AgentCoreEvent::getType)
                .containsExactly(AgentCoreEventType.MODEL_CALL_STARTED, AgentCoreEventType.MODEL_FAILED);
    }

    private AgentExecutionCommand command(AgentEventSink sink) {
        return AgentExecutionCommand.builder()
                .sessionId("session-1")
                .runId("run-1")
                .turnId("turn-1")
                .userInput("hello")
                .systemPrompt("system")
                .eventSink(sink)
                .build();
    }
}
