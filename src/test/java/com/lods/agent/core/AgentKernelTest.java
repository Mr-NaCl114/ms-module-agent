package com.lods.agent.core;

import com.lods.agent.core.engine.AgentKernel;
import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.engine.AgentKernelExecutionCommand;
import com.lods.agent.core.model.engine.AgentKernelResumeCommand;
import com.lods.agent.core.model.model.AgentModelCall;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.engine.AgentPausedTurnQuery;
import com.lods.agent.core.model.event.AgentRunEvent;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.core.model.tool.AgentToolCall;
import com.lods.agent.core.model.tool.AgentToolExecutionCommand;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.model.tool.AgentToolInvocationCommand;
import com.lods.agent.core.model.model.ModelFinishReason;
import com.lods.agent.core.model.model.ModelUsage;
import com.lods.agent.core.model.context.PromptTokenEstimateQuery;
import com.lods.agent.core.model.tool.ToolDecisionCommand;
import com.lods.agent.core.model.tool.ToolExecutionStatus;
import com.lods.agent.core.spi.AgentLoopPort;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

class AgentKernelTest {

    private final AgentKernel kernel = new AgentKernel(text -> text.length());

    @Test
    void executesOneLoopAndEmitsKernelStart() {
        List<AgentRunEvent> events = new ArrayList<>();
        AgentExecutionOutcome outcome = kernel.execute(
                new AgentKernelExecutionCommand<>(request(), fakeLoop(), events::add));

        assertThat(outcome.kind()).isEqualTo(AgentExecutionKind.COMPLETED);
        assertThat(outcome.finalText()).isEqualTo("result");
        assertThat(events).extracting(AgentRunEvent::type)
                .containsExactly(
                        AgentEventType.KERNEL_STARTED,
                        AgentEventType.MODEL_ITERATION);
    }

    @Test
    void mapsFinishReasonToCoreErrorCode() {
        AgentExecutionOutcome outcome = kernel.execute(new AgentKernelExecutionCommand<>(
                request(), terminalLoop(ModelFinishReason.LENGTH), ignored -> {
                }));

        assertThat(outcome.kind()).isEqualTo(AgentExecutionKind.FAILED);
        assertThat(outcome.errorCode()).isEqualTo(AgentCoreErrorCode.MODEL_LENGTH_LIMIT);
    }

    @Test
    void resumeReadsPausedTurnAndExecutesValidatedDecisions() {
        List<AgentRunEvent> events = new ArrayList<>();
        AtomicBoolean toolsExecuted = new AtomicBoolean();

        AgentExecutionOutcome outcome = kernel.resume(new AgentKernelResumeCommand<>(
                request(), "paused-response",
                List.of(new ToolDecisionCommand("call-1", true, null)),
                resumeLoop(toolsExecuted), events::add));

        assertThat(toolsExecuted).isTrue();
        assertThat(outcome.kind()).isEqualTo(AgentExecutionKind.COMPLETED);
        assertThat(outcome.finalText()).isEqualTo("resumed");
        assertThat(events).extracting(AgentRunEvent::type)
                .containsExactly(
                        AgentEventType.KERNEL_RESUMED,
                        AgentEventType.TOOL_COMPLETED,
                        AgentEventType.MODEL_ITERATION);
    }

    @Test
    void emitsWholeToolBatchBeforeWaitingForApproval() {
        List<AgentRunEvent> events = new ArrayList<>();
        AgentExecutionOutcome outcome = kernel.execute(new AgentKernelExecutionCommand<>(
                request(), waitingLoop(), events::add));

        assertThat(outcome.kind()).isEqualTo(AgentExecutionKind.WAITING_USER);
        assertThat(outcome.awaitingToolCallKeys()).containsExactly("call-1", "call-2");
        assertThat(events).extracting(AgentRunEvent::type)
                .containsExactly(
                        AgentEventType.KERNEL_STARTED,
                        AgentEventType.MODEL_ITERATION,
                        AgentEventType.TOOL_REQUESTED);
    }

    private AgentExecutionRequest request() {
        return new AgentExecutionRequest(
                "session", "run", "default", "Agent",
                "role", "system", "tools", "question",
                "model", 10_000, 1_000, 8, 4, 12_000, 0.70, 0.30, List.of());
    }

    private AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> fakeLoop() {
        return terminalLoop(ModelFinishReason.STOP);
    }

    private AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> terminalLoop(ModelFinishReason finishReason) {
        return new AgentLoopPort<>() {
            @Override
            public AgentModelTurn callModel(AgentModelInvocationCommand command) {
                return AgentModelTurn.builder()
                        .responseHandle("response")
                        .text("result")
                        .finishReason(finishReason)
                        .toolCalls(List.of())
                        .awaitingDecisionKeys(List.of())
                        .usage(ModelUsage.empty())
                        .build();
            }

            @Override
            public AgentModelTurn pausedTurn(AgentPausedTurnQuery query) {
                throw new UnsupportedOperationException();
            }

            @Override
            public AgentToolExecutionResult executeTools(AgentToolInvocationCommand command) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int estimatePromptTokens(PromptTokenEstimateQuery query) {
                return query.getSystemPrompt().length();
            }
        };
    }

    private AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> resumeLoop(
            AtomicBoolean toolsExecuted) {
        return new AgentLoopPort<>() {
            @Override
            public AgentModelTurn callModel(AgentModelInvocationCommand command) {
                return AgentModelTurn.builder()
                        .responseHandle("continued")
                        .text("resumed")
                        .finishReason(ModelFinishReason.STOP)
                        .toolCalls(List.of())
                        .awaitingDecisionKeys(List.of())
                        .usage(ModelUsage.empty())
                        .build();
            }

            @Override
            public AgentModelTurn pausedTurn(AgentPausedTurnQuery query) {
                return AgentModelTurn.builder()
                        .responseHandle(query.getResponseHandle())
                        .text("")
                        .finishReason(ModelFinishReason.TOOL_CALLS)
                        .toolCalls(List.of(new AgentToolCall("call-1", "echo")))
                        .awaitingDecisionKeys(List.of())
                        .usage(ModelUsage.empty())
                        .build();
            }

            @Override
            public AgentToolExecutionResult executeTools(AgentToolInvocationCommand invocation) {
                AgentToolExecutionCommand command = invocation.getExecution();
                assertThat(command.decisions())
                        .extracting(ToolDecisionCommand::toolCallKey)
                        .containsExactly("call-1");
                toolsExecuted.set(true);
                return AgentToolExecutionResult.builder()
                        .continuationHandle(command.responseHandle())
                        .status(ToolExecutionStatus.SUCCESS)
                        .toolCallCount(1)
                        .completedToolKeys(List.of("call-1"))
                        .summary("completed")
                        .build();
            }

            @Override
            public int estimatePromptTokens(PromptTokenEstimateQuery query) {
                return query.getSystemPrompt().length();
            }
        };
    }

    private AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> waitingLoop() {
        return new AgentLoopPort<>() {
            @Override
            public AgentModelTurn callModel(AgentModelInvocationCommand command) {
                return AgentModelTurn.builder()
                        .responseHandle("paused-response")
                        .text("")
                        .finishReason(ModelFinishReason.TOOL_CALLS)
                        .toolCalls(List.of(
                                new AgentToolCall("call-1", "first"),
                                new AgentToolCall("call-2", "second")))
                        .awaitingDecisionKeys(List.of("call-1", "call-2"))
                        .usage(ModelUsage.empty())
                        .build();
            }

            @Override
            public AgentModelTurn pausedTurn(AgentPausedTurnQuery query) {
                throw new UnsupportedOperationException();
            }

            @Override
            public AgentToolExecutionResult executeTools(AgentToolInvocationCommand command) {
                throw new UnsupportedOperationException();
            }

            @Override
            public int estimatePromptTokens(PromptTokenEstimateQuery query) {
                return query.getSystemPrompt().length();
            }
        };
    }
}
