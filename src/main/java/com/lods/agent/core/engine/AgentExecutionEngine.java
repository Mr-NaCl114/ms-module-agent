package com.lods.agent.core.engine;

import com.lods.agent.core.model.engine.AgentExecutionCommand;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionStatus;
import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.core.port.AgentModelInvocationPort;
import lombok.RequiredArgsConstructor;

import java.time.Clock;

/**
 * 单次执行片段内核：推进模型端口、发出内核事件并返回结构化结局。
 */
@RequiredArgsConstructor
public class AgentExecutionEngine {

    private final AgentModelInvocationPort modelInvocationPort;
    private final CompletionPolicy completionPolicy;
    private final Clock clock;

    public AgentExecutionOutcome execute(AgentExecutionCommand command) {
        emit(command, AgentCoreEvent.builder()
                .sessionId(command.getSessionId())
                .runId(command.getRunId())
                .type(AgentCoreEventType.MODEL_CALL_STARTED)
                .occurredAt(clock.instant())
                .build());
        try {
            AgentModelInvocationCommand invocation = AgentModelInvocationCommand.builder()
                    .sessionId(command.getSessionId())
                    .runId(command.getRunId())
                    .userInput(command.getUserInput())
                    .systemPrompt(command.getSystemPrompt())
                    .toolPrompt(command.getToolPrompt())
                    .eventSink(command.getEventSink())
                    .build();

            //  模型Call
            AgentModelResponse response = modelInvocationPort.invoke(invocation);
            AgentExecutionOutcome outcome = completionPolicy.judge(response);
            if (outcome.getStatus() == AgentExecutionStatus.COMPLETED) {
                emit(command, AgentCoreEvent.builder()
                        .sessionId(command.getSessionId())
                        .runId(command.getRunId())
                        .type(AgentCoreEventType.MODEL_COMPLETED)
                        .occurredAt(clock.instant())
                        .finalText(outcome.getFinalText())
                        .usage(outcome.getUsage())
                        .build());
            } else {
                emit(command, AgentCoreEvent.builder()
                        .sessionId(command.getSessionId())
                        .runId(command.getRunId())
                        .type(AgentCoreEventType.MODEL_FAILED)
                        .occurredAt(clock.instant())
                        .errorCode(outcome.getErrorCode())
                        .errorMessage(outcome.getErrorMessage())
                        .usage(outcome.getUsage())
                        .build());
            }
            return outcome;
        } catch (RuntimeException exception) {
            Throwable root = exception;
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            String message = root.getMessage();
            if (message == null || message.isBlank()) {
                message = exception.getClass().getSimpleName();
            }
            message = message.length() <= 500 ? message : message.substring(0, 500);
            emit(command, AgentCoreEvent.builder()
                    .sessionId(command.getSessionId())
                    .runId(command.getRunId())
                    .type(AgentCoreEventType.MODEL_FAILED)
                    .occurredAt(clock.instant())
                    .errorCode("MODEL_CALL_FAILED")
                    .errorMessage(message)
                    .build());
            return AgentExecutionOutcome.builder()
                    .status(AgentExecutionStatus.FAILED)
                    .errorCode("MODEL_CALL_FAILED")
                    .errorMessage(message)
                    .build();
        }
    }

    private void emit(AgentExecutionCommand command, AgentCoreEvent event) {
        if (command.getEventSink() != null) {
            command.getEventSink().emit(event);
        }
    }

}
