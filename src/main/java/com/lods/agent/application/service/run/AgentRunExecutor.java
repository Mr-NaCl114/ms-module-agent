package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.*;
import com.lods.agent.application.port.AgentDefinitionPort;
import com.lods.agent.core.assembler.AgentCoreAssembler;
import com.lods.agent.core.engine.AgentExecutionEngine;
import com.lods.agent.core.model.engine.AgentExecutionCommand;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionStatus;
import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.port.AgentEventSink;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunClaimCommand;
import com.lods.agent.domain.model.run.AgentRunTransitionCommand;
import com.lods.agent.domain.model.session.ReleaseAgentRunCommand;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AgentTurnStatusCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import com.lods.agent.model.turn.TurnStatus;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 运行执行编排器：领取运行、驱动内核、推进运行/轮次状态并持久化终态事件。
 */
@Service
@RequiredArgsConstructor
public class AgentRunExecutor {

    private static final Logger log = LoggerFactory.getLogger(AgentRunExecutor.class);

    private final AgentRunDomainService runDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentDefinitionPort definitionPort;
    private final AgentExecutionEngine executionEngine;
    private final AgentRunEventApplicationService eventService;
    private final String instanceId = "agent-" + UUID.randomUUID();

    public void execute(String runId) {
        AgentRun initial = runDomainService.requireById(runId);
        if (initial.getState() != RunState.ACCEPTED) {
            return;
        }
        try {
            runDomainService.claim(AgentRunClaimCommand.builder()
                    .runId(runId)
                    .ownerInstance(instanceId)
                    .leaseUntil(Instant.now().plusSeconds(120))
                    .build());
        } catch (AgentException exception) {
            if (exception.getErrorCode() == AgentErrorCode.RUN_STATE_INVALID) {
                return;
            }
            throw exception;
        }

        AtomicReference<RunState> currentState = new AtomicReference<>(RunState.PREPARING);
        String sessionId = initial.getSessionId();
        String turnId = initial.getTurnId();
        try {
            transition(runId, currentState, RunState.RUNNING_MODEL, null, null);
            AgentTurn turn = turnDomainService.findById(turnId)
                    .orElseThrow(() -> new AgentException(AgentErrorCode.RUN_NOT_FOUND));
            com.lods.agent.domain.model.session.AgentSession session =
                    sessionDomainService.requireById(sessionId);
            AgentDefinitionResult definition = definitionPort.resolve(session.getAgentCode());
            turnDomainService.updateStatus(AgentTurnStatusCommand.builder()
                    .turnId(turnId)
                    .status(TurnStatus.RUNNING)
                    .build());
            eventService.append(AppendRunEventCommand.builder()
                    .runId(runId)
                    .type(RunEventType.RUN_STARTED)
                    .payload(new RunEventPayload())
                    .build());

            AgentEventSink eventSink = event -> handleCoreEvent(runId, currentState, event);
            AgentExecutionStartCommand startCommand = AgentExecutionStartCommand.builder()
                    .sessionId(sessionId)
                    .runId(runId)
                    .turnId(turnId)
                    .userInput(turn.getContent())
                    .systemPrompt(combinePrompt(definition))
                    .toolPrompt(definition.getToolPrompt())
                    .demoToolEnabled(definition.getDemoToolEnabled())
                    .eventSink(eventSink)
                    .build();
            AgentExecutionCommand coreCommand =
                    AgentCoreAssembler.INSTANCE.toExecutionCommand(startCommand);
            AgentExecutionOutcome outcome = executionEngine.execute(coreCommand);
            AgentExecutionOutcomeResult result =
                    AgentCoreAssembler.INSTANCE.toOutcomeResult(outcome);

            if (AgentExecutionStatus.COMPLETED.name().equals(result.getStatus())) {
                complete(runId, turnId, sessionId, currentState, result);
            } else {
                fail(runId, turnId, sessionId, currentState, result.getErrorCode(),
                        result.getErrorMessage(), result.getUsage());
            }
        } catch (RuntimeException exception) {
            log.error("Agent run {} failed unexpectedly", runId, exception);
            failUnexpected(runId, turnId, exception);
        } finally {
            sessionDomainService.releaseRun(ReleaseAgentRunCommand.builder()
                    .sessionId(sessionId)
                    .runId(runId)
                    .build());
        }
    }

    private void handleCoreEvent(
            String runId,
            AtomicReference<RunState> currentState,
            AgentCoreEvent event) {
        if (event.getType() == AgentCoreEventType.TOOL_STARTED
                && currentState.get() == RunState.RUNNING_MODEL) {
            transition(runId, currentState, RunState.RUNNING_TOOLS, null, null);
        } else if (event.getType() == AgentCoreEventType.TOOL_COMPLETED
                && currentState.get() == RunState.RUNNING_TOOLS) {
            transition(runId, currentState, RunState.RUNNING_MODEL, null, null);
        }
        eventService.append(AgentCoreAssembler.INSTANCE.toAppendRunEventCommand(event));
    }

    private void complete(
            String runId,
            String turnId,
            String sessionId,
            AtomicReference<RunState> currentState,
            AgentExecutionOutcomeResult result) {
        transition(runId, currentState, RunState.COMPLETED, null, null);
        turnDomainService.updateStatus(AgentTurnStatusCommand.builder()
                .turnId(turnId)
                .status(TurnStatus.COMPLETED)
                .responseText(result.getFinalText())
                .build());
        releaseSessionSlot(sessionId, runId);
        eventService.append(AppendRunEventCommand.builder()
                .runId(runId)
                .type(RunEventType.RUN_COMPLETED)
                .payload(RunEventPayload.builder()
                        .finalText(result.getFinalText())
                        .usage(result.getUsage())
                        .build())
                .build());
    }

    private void fail(
            String runId,
            String turnId,
            String sessionId,
            AtomicReference<RunState> currentState,
            String errorCode,
            String errorMessage,
            ModelUsageResult usage) {
        transition(runId, currentState, RunState.FAILED, errorCode, errorMessage);
        turnDomainService.updateStatus(AgentTurnStatusCommand.builder()
                .turnId(turnId)
                .status(TurnStatus.FAILED)
                .errorCode(errorCode)
                .build());
        releaseSessionSlot(sessionId, runId);
        eventService.append(AppendRunEventCommand.builder()
                .runId(runId)
                .type(RunEventType.RUN_FAILED)
                .payload(RunEventPayload.builder()
                        .errorCode(errorCode)
                        .errorMessage(errorMessage)
                        .usage(usage)
                        .build())
                .build());
    }

    private void failUnexpected(String runId, String turnId, RuntimeException exception) {
        try {
            AgentRun run = runDomainService.requireById(runId);
            if (isTerminal(run.getState())) {
                return;
            }
            AtomicReference<RunState> actualState = new AtomicReference<>(run.getState());
            String message = exception.getMessage() == null
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();
            fail(runId, turnId, run.getSessionId(), actualState,
                    AgentErrorCode.INTERNAL_ERROR.code(),
                    message.length() <= 500 ? message : message.substring(0, 500), null);
        } catch (RuntimeException ignored) {
            log.warn("Unable to persist failure for run {}", runId, ignored);
        }
    }

    private void transition(
            String runId,
            AtomicReference<RunState> currentState,
            RunState targetState,
            String errorCode,
            String errorMessage) {
        RunState expected = currentState.get();
        runDomainService.transition(AgentRunTransitionCommand.builder()
                .runId(runId)
                .expectedState(expected)
                .targetState(targetState)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build());
        currentState.set(targetState);
    }

    private void releaseSessionSlot(String sessionId, String runId) {
        sessionDomainService.releaseRun(ReleaseAgentRunCommand.builder()
                .sessionId(sessionId)
                .runId(runId)
                .build());
    }

    private boolean isTerminal(RunState state) {
        return state == RunState.COMPLETED
                || state == RunState.FAILED
                || state == RunState.CANCELLED
                || state == RunState.INTERRUPTED;
    }

    private String combinePrompt(AgentDefinitionResult definition) {
        String toolPrompt = definition.getToolPrompt();
        if (toolPrompt == null || toolPrompt.isBlank()) {
            return definition.getSystemPrompt();
        }
        return definition.getSystemPrompt() + "\n\n" + toolPrompt;
    }
}
