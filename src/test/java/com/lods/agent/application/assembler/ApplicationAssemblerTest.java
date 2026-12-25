package com.lods.agent.application.assembler;

import com.lods.agent.application.model.run.AgentRunFinalizationCommand;
import com.lods.agent.application.model.run.AgentRunProgressCommand;
import com.lods.agent.application.model.run.AgentRunStartCommand;
import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.application.model.run.RunEventPayload;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import com.lods.agent.model.turn.TurnStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationAssemblerTest {

    private final ApplicationAssembler assembler =
            Mappers.getMapper(ApplicationAssembler.class);

    @Test
    void mapsRunStartCommands() {
        Instant occurredAt = Instant.parse("2026-12-25T01:02:03Z");
        AgentRunStartCommand command = AgentRunStartCommand.builder()
                .runId("run-1")
                .turnId("turn-1")
                .occurredAt(occurredAt)
                .expectedRunState(RunState.PREPARING)
                .targetRunState(RunState.RUNNING_MODEL)
                .targetTurnStatus(TurnStatus.RUNNING)
                .eventType(RunEventType.RUN_STARTED)
                .eventPayload(new RunEventPayload())
                .build();

        var transition = assembler.toRunTransitionCommand(command);
        var turnStatus = assembler.toTurnStatusCommand(command);
        AppendRunEventCommand event = assembler.toRunStartedEventCommand(command);

        assertThat(transition.getExpectedState()).isEqualTo(RunState.PREPARING);
        assertThat(transition.getTargetState()).isEqualTo(RunState.RUNNING_MODEL);
        assertThat(transition.getRunId()).isEqualTo("run-1");
        assertThat(transition.getErrorCode()).isNull();
        assertThat(turnStatus.getStatus()).isEqualTo(TurnStatus.RUNNING);
        assertThat(turnStatus.getTurnId()).isEqualTo("turn-1");
        assertThat(event.getType()).isEqualTo(RunEventType.RUN_STARTED);
        assertThat(event.getPayload()).isNotNull();
        assertThat(event.getOccurredAt()).isEqualTo(occurredAt);
    }

    @Test
    void mapsProgressAndFinalizationCommands() {
        Instant progressAt = Instant.parse("2026-12-25T01:02:04Z");
        AgentRunProgressCommand progress = AgentRunProgressCommand.builder()
                .runId("run-1")
                .expectedState(RunState.RUNNING_MODEL)
                .targetState(RunState.RUNNING_TOOLS)
                .event(AppendRunEventCommand.builder()
                        .runId("run-1")
                        .type(RunEventType.TOOL_STARTED)
                        .occurredAt(progressAt)
                        .build())
                .build();
        String longError = "x".repeat(2005);
        AgentRunFinalizationCommand failed = AgentRunFinalizationCommand.builder()
                .runId("run-1")
                .turnId("turn-1")
                .sessionId("session-1")
                .expectedState(RunState.RUNNING_TOOLS)
                .targetState(RunState.FAILED)
                .errorCode("TOOL_FAILED")
                .errorMessage(longError)
                .occurredAt(Instant.parse("2026-12-25T01:02:05Z"))
                .turnStatus(TurnStatus.FAILED)
                .eventType(RunEventType.RUN_FAILED)
                .transitionErrorMessage(longError.substring(0, 2000))
                .build();

        var progressTransition = assembler.toRunTransitionCommand(progress);
        var failedTransition = assembler.toRunTransitionCommand(failed);
        var failedTurn = assembler.toTurnStatusCommand(failed);
        var release = assembler.toReleaseAgentRunCommand(failed);
        AppendRunEventCommand failedEvent = assembler.toRunFinishedEventCommand(failed);

        assertThat(progressTransition.getOccurredAt()).isEqualTo(progressAt);
        assertThat(progressTransition.getErrorCode()).isNull();
        assertThat(failedTransition.getErrorMessage()).hasSize(2000);
        assertThat(failedTurn.getStatus()).isEqualTo(TurnStatus.FAILED);
        assertThat(failedTurn.getErrorCode()).isEqualTo("TOOL_FAILED");
        assertThat(release.getSessionId()).isEqualTo("session-1");
        assertThat(failedEvent.getType()).isEqualTo(RunEventType.RUN_FAILED);
        assertThat(failedEvent.getPayload().getErrorCode()).isEqualTo("TOOL_FAILED");
        assertThat(failedEvent.getPayload().getErrorMessage()).isEqualTo(longError);
    }
}
