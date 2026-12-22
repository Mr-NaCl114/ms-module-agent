package com.lods.agent.core.engine;

import com.lods.agent.core.context.ContextBudget;
import com.lods.agent.core.context.SessionCompactionPolicy;
import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.agent.core.error.AgentCoreException;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.engine.AgentKernelExecutionCommand;
import com.lods.agent.core.model.engine.AgentKernelResumeCommand;
import com.lods.agent.core.model.model.AgentModelCall;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.event.AgentRunEvent;
import com.lods.agent.core.model.tool.AgentToolCall;
import com.lods.agent.core.model.tool.AgentToolExecutionCommand;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.model.tool.AgentToolInvocationCommand;
import com.lods.agent.core.model.engine.AgentPausedTurnQuery;
import com.lods.agent.core.model.context.ContextBudgetValidationCommand;
import com.lods.agent.core.model.model.ModelUsage;
import com.lods.agent.core.model.context.PromptTokenEstimateQuery;
import com.lods.agent.core.model.tool.ToolDecisionCommand;
import com.lods.agent.core.model.tool.ToolDecisionValidationCommand;
import com.lods.agent.core.prompt.SystemPromptAssembler;
import com.lods.agent.core.spi.AgentLoopPort;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Agent 单次执行片段的受控模型/工具循环。
 * 核心跳转：AgentExecutionRequest -> 模型回合/工具批次 -> AgentExecutionOutcome。
 */
public abstract class AbstractAgentKernel<M extends AgentModelTurn, T extends AgentToolExecutionResult> {

    private final SystemPromptAssembler promptAssembler;
    private final ContextBudget contextBudget;
    private final SessionCompactionPolicy compactionPolicy;
    private final FinishReasonResolver finishReasonResolver;
    private final ToolDecisionResolver toolDecisionResolver;

    protected AbstractAgentKernel(SystemPromptAssembler promptAssembler,
                                  ContextBudget contextBudget,
                                  SessionCompactionPolicy compactionPolicy,
                                  FinishReasonResolver finishReasonResolver,
                                  ToolDecisionResolver toolDecisionResolver) {
        this.promptAssembler = promptAssembler;
        this.contextBudget = contextBudget;
        this.compactionPolicy = compactionPolicy;
        this.finishReasonResolver = finishReasonResolver;
        this.toolDecisionResolver = toolDecisionResolver;
    }

    public final AgentExecutionOutcome execute(AgentKernelExecutionCommand<M, T> command) {
        AgentExecutionRequest request = command.getRequest();
        AgentLoopPort<M, T> loop = command.getLoop();
        Consumer<AgentRunEvent> eventSink = command.getEventSink();
        validate(request);
        String systemPrompt = promptAssembler.assemble(request);
        SessionCompactionPolicy.CompactionBudget compaction = compactionPolicy.resolve(request);
        eventSink.accept(AgentRunEvent.of(AgentEventType.KERNEL_STARTED));

        Counter counter = new Counter();
        AgentModelTurn turn = callModel(
                request, systemPrompt, request.userInput(), null, compaction, counter, loop, eventSink);
        return continueLoop(request, systemPrompt, compaction, turn, counter, loop, eventSink);
    }

    public final AgentExecutionOutcome resume(AgentKernelResumeCommand<M, T> command) {
        AgentExecutionRequest request = command.getRequest();
        String pausedSessionEventId = command.getPausedSessionEventId();
        List<ToolDecisionCommand> decisions = command.getDecisions();
        AgentLoopPort<M, T> loop = command.getLoop();
        Consumer<AgentRunEvent> eventSink = command.getEventSink();
        validate(request);
        if (pausedSessionEventId == null || pausedSessionEventId.isBlank()) {
            throw new AgentCoreException(AgentCoreErrorCode.RESUME_HANDLE_REQUIRED);
        }
        String systemPrompt = promptAssembler.assemble(request);
        SessionCompactionPolicy.CompactionBudget compaction = compactionPolicy.resolve(request);
        eventSink.accept(AgentRunEvent.of(AgentEventType.KERNEL_RESUMED));

        Counter counter = new Counter();
        AgentModelTurn pausedTurn = loop.pausedTurn(new AgentPausedTurnQuery(
                request, pausedSessionEventId, eventSink));
        List<ToolDecisionCommand> validated = toolDecisionResolver.validate(
                new ToolDecisionValidationCommand(pausedTurn, decisions));
        counter.toolCalls = validated.size();
        if (counter.toolCalls > request.maxToolCalls()) {
            return limitExceeded(ModelUsage.empty());
        }
        T toolResult = loop.executeTools(new AgentToolInvocationCommand(
                AgentToolExecutionCommand.builder()
                        .request(request)
                        .responseHandle(pausedSessionEventId)
                        .decisions(validated)
                        .maxResultChars(request.maxToolResultChars())
                        .build(),
                eventSink));
        emitToolCompleted(eventSink, toolResult);
        AgentModelTurn turn = callModel(
                request, systemPrompt, null, toolResult, compaction, counter, loop, eventSink);
        return continueLoop(request, systemPrompt, compaction, turn, counter, loop, eventSink);
    }

    private AgentExecutionOutcome continueLoop(
            AgentExecutionRequest request,
            String systemPrompt,
            SessionCompactionPolicy.CompactionBudget compaction,
            AgentModelTurn current,
            Counter counter,
            AgentLoopPort<M, T> loop,
            Consumer<AgentRunEvent> eventSink) {
        AgentModelTurn turn = current;
        while (true) {
            if (!turn.awaitingDecisionKeys().isEmpty()) {
                counter.toolCalls += turn.toolCalls().size();
                if (counter.toolCalls > request.maxToolCalls()) {
                    return limitExceeded(turn.usage());
                }
                emitToolRequested(eventSink, turn.toolCalls());
                return AgentExecutionOutcome.waiting(
                        turn.responseHandle(), List.copyOf(turn.awaitingDecisionKeys()), turn.usage());
            }
            if (turn.toolCalls().isEmpty()) {
                return finishReasonResolver.resolve(turn);
            }

            counter.toolCalls += turn.toolCalls().size();
            if (counter.toolCalls > request.maxToolCalls()) {
                return limitExceeded(turn.usage());
            }
            emitToolRequested(eventSink, turn.toolCalls());
            T toolResult = loop.executeTools(new AgentToolInvocationCommand(
                    AgentToolExecutionCommand.builder()
                            .request(request)
                            .responseHandle(turn.responseHandle())
                            .decisions(List.of())
                            .maxResultChars(request.maxToolResultChars())
                            .build(),
                    eventSink));
            emitToolCompleted(eventSink, toolResult);
            turn = callModel(
                    request, systemPrompt, null, toolResult, compaction, counter, loop, eventSink);
        }
    }

    private AgentModelTurn callModel(
            AgentExecutionRequest request,
            String systemPrompt,
            String userInput,
            AgentToolExecutionResult toolResult,
            SessionCompactionPolicy.CompactionBudget compaction,
            Counter counter,
            AgentLoopPort<M, T> loop,
            Consumer<AgentRunEvent> eventSink) {
        if (counter.modelCalls >= request.maxModelCalls()) {
            throw new AgentCoreException(AgentCoreErrorCode.LIMIT_EXCEEDED);
        }
        contextBudget.validate(new ContextBudgetValidationCommand(
                request,
                systemPrompt,
                userInput == null ? "" : userInput,
                loop.estimatePromptTokens(new PromptTokenEstimateQuery(request, systemPrompt))));
        eventSink.accept(AgentRunEvent.of(AgentEventType.MODEL_ITERATION));
        AgentModelTurn turn = loop.callModel(new AgentModelInvocationCommand(
                AgentModelCall.builder()
                        .request(request)
                        .systemPrompt(systemPrompt)
                        .userInput(userInput)
                        .toolResult(toolResult)
                        .compactionTriggerTokens(compaction.triggerTokens())
                        .compactionRetainTokens(compaction.retainTokens())
                        .build(),
                eventSink));
        counter.modelCalls++;
        return turn;
    }

    private void validate(AgentExecutionRequest request) {
        if (request.sessionId() == null || request.sessionId().isBlank()) {
            throw new AgentCoreException(AgentCoreErrorCode.SESSION_ID_REQUIRED);
        }
        if (request.userInput() == null || request.userInput().isBlank()) {
            throw new AgentCoreException(AgentCoreErrorCode.USER_INPUT_REQUIRED);
        }
        if (request.maxModelCalls() <= 0 || request.maxToolCalls() <= 0) {
            throw new AgentCoreException(AgentCoreErrorCode.CALL_LIMITS_INVALID);
        }
        if (request.contextTriggerRatio() <= 0 || request.contextTriggerRatio() >= 1
                || request.contextRetainRatio() <= 0 || request.contextRetainRatio() >= 1) {
            throw new AgentCoreException(AgentCoreErrorCode.CONTEXT_RATIOS_INVALID);
        }
    }

    private static AgentExecutionOutcome limitExceeded(ModelUsage usage) {
        return AgentExecutionOutcome.failed(
                AgentExecutionKind.LIMIT_EXCEEDED, AgentCoreErrorCode.LIMIT_EXCEEDED, usage);
    }

    private static void emitToolRequested(Consumer<AgentRunEvent> eventSink, List<AgentToolCall> calls) {
        eventSink.accept(AgentRunEvent.of(
                AgentEventType.TOOL_REQUESTED,
                Map.of("calls", calls.stream()
                        .map(call -> Map.of("id", call.key(), "name", call.name()))
                        .toList())));
    }

    private static void emitToolCompleted(Consumer<AgentRunEvent> eventSink,
                                          AgentToolExecutionResult result) {
        eventSink.accept(AgentRunEvent.of(
                AgentEventType.TOOL_COMPLETED,
                Map.of(
                        "status", result.status().name(),
                        "count", result.toolCallCount(),
                        "results", result.completedToolKeys().stream()
                                .map(key -> Map.of("id", key, "name", ""))
                                .toList())));
    }

    private static final class Counter {
        private int modelCalls;
        private int toolCalls;
    }
}
