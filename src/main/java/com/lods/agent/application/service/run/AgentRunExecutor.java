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
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunClaimCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.model.run.RunState;
import com.lods.types.error.ProjectException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 运行执行编排器：事务外驱动模型和工具，逐段用 application 短事务提交状态与事件。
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
    private final AgentRunTransactionService runTransactionService;
    private final Clock clock;
    private final String instanceId = "agent-" + UUID.randomUUID();

    public void execute(String runId) {
        AgentRun initial = runDomainService.requireById(runId);
        if (initial.getState() != RunState.ACCEPTED) {
            return;
        }
        Instant claimTime = clock.instant();
        try {
            runDomainService.claim(AgentRunClaimCommand.builder()
                    .runId(runId)
                    .ownerInstance(instanceId)
                    .leaseUntil(claimTime.plusSeconds(120))
                    .occurredAt(claimTime)
                    .build());
        } catch (ProjectException exception) {
            if (exception.getErrorCode() == AgentErrorCode.RUN_STATE_INVALID) {
                return;
            }
            throw exception;
        }

        AtomicReference<RunState> currentState = new AtomicReference<>(RunState.PREPARING);
        String sessionId = initial.getSessionId();
        String turnId = initial.getTurnId();
        try {
            RunEventResult started = runTransactionService.start(AgentRunStartCommand.builder()
                    .runId(runId)
                    .turnId(turnId)
                    .occurredAt(clock.instant())
                    .build());
            currentState.set(RunState.RUNNING_MODEL);
            eventService.publish(started);

            AgentTurn turn = turnDomainService.findById(turnId)
                    .orElseThrow(() -> ProjectException.of(AgentErrorCode.RUN_NOT_FOUND));
            AgentSession session = sessionDomainService.requireById(sessionId);
            AgentDefinitionResult definition = definitionPort.resolve(session.getAgentCode());
            AgentEventSink eventSink = event -> handleCoreEvent(runId, currentState, event);
            String systemPrompt = StringUtils.isBlank(definition.getToolPrompt())
                    ? definition.getSystemPrompt()
                    : definition.getSystemPrompt() + "\n\n" + definition.getToolPrompt();
            AgentExecutionStartCommand startCommand = AgentExecutionStartCommand.builder()
                    .sessionId(sessionId)
                    .runId(runId)
                    .turnId(turnId)
                    .userInput(turn.getContent())
                    .systemPrompt(systemPrompt)
                    .toolPrompt(definition.getToolPrompt())
                    .eventSink(eventSink)
                    .build();
            AgentExecutionCommand coreCommand =
                    AgentCoreAssembler.INSTANCE.toExecutionCommand(startCommand);

            // 模型Call
            AgentExecutionOutcome outcome = executionEngine.execute(coreCommand);
            AgentExecutionOutcomeResult result =
                    AgentCoreAssembler.INSTANCE.toOutcomeResult(outcome);

            if (AgentExecutionStatus.COMPLETED.name().equals(result.getStatus())) {
                finalizeRun(AgentRunFinalizationCommand.builder()
                        .runId(runId)
                        .turnId(turnId)
                        .sessionId(sessionId)
                        .expectedState(currentState.get())
                        .targetState(RunState.COMPLETED)
                        .finalText(result.getFinalText())
                        .usage(result.getUsage())
                        .occurredAt(clock.instant())
                        .build(), currentState);
            } else {
                finalizeRun(AgentRunFinalizationCommand.builder()
                        .runId(runId)
                        .turnId(turnId)
                        .sessionId(sessionId)
                        .expectedState(currentState.get())
                        .targetState(RunState.FAILED)
                        .errorCode(result.getErrorCode())
                        .errorMessage(result.getErrorMessage())
                        .usage(result.getUsage())
                        .occurredAt(clock.instant())
                        .build(), currentState);
            }
        } catch (RuntimeException exception) {
            log.error("Agent run {} failed unexpectedly", runId, exception);
            persistUnexpectedFailure(runId, turnId, exception);
        }
    }

    private void handleCoreEvent(
            String runId,
            AtomicReference<RunState> currentState,
            AgentCoreEvent event) {
        RunState expected = currentState.get();
        RunState target = resolveEventState(expected, event.getType());
        AppendRunEventCommand eventCommand =
                AgentCoreAssembler.INSTANCE.toAppendRunEventCommand(event);
        RunEventResult result = runTransactionService.progress(AgentRunProgressCommand.builder()
                .runId(runId)
                .expectedState(expected)
                .targetState(target)
                .event(eventCommand)
                .build());
        if (ObjectUtils.isNotEmpty(target)) {
            currentState.set(target);
        }
        eventService.publish(result);
    }

    private RunState resolveEventState(RunState current, AgentCoreEventType eventType) {
        if (eventType == AgentCoreEventType.TOOL_STARTED
                && current == RunState.RUNNING_MODEL) {
            return RunState.RUNNING_TOOLS;
        }
        if (eventType == AgentCoreEventType.TOOL_COMPLETED
                && current == RunState.RUNNING_TOOLS) {
            return RunState.RUNNING_MODEL;
        }
        return null;
    }

    private void persistUnexpectedFailure(
            String runId,
            String turnId,
            RuntimeException exception) {
        try {
            AgentRun run = runDomainService.requireById(runId);
            if (run.getState().isTerminal()) {
                return;
            }
            String message = StringUtils.defaultIfBlank(
                    exception.getMessage(),
                    exception.getClass().getSimpleName());
            AtomicReference<RunState> actualState = new AtomicReference<>(run.getState());
            finalizeRun(AgentRunFinalizationCommand.builder()
                    .runId(runId)
                    .turnId(turnId)
                    .sessionId(run.getSessionId())
                    .expectedState(run.getState())
                    .targetState(RunState.FAILED)
                    .errorCode(AgentErrorCode.INTERNAL_ERROR.code())
                    .errorMessage(StringUtils.left(message, 500))
                    .occurredAt(clock.instant())
                    .build(), actualState);
        } catch (RuntimeException persistenceException) {
            log.warn("Unable to persist failure for run {}", runId, persistenceException);
        }
    }

    private void finalizeRun(
            AgentRunFinalizationCommand command,
            AtomicReference<RunState> currentState) {
        RunEventResult result = runTransactionService.finalizeRun(command);
        currentState.set(command.getTargetState());
        eventService.publish(result);
    }
}
