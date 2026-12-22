package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.model.AgentModelCall;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.engine.AgentPausedTurnQuery;
import com.lods.agent.core.model.event.AgentRunEvent;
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
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.model.MessageAggregator;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallDecision;
import org.springframework.ai.model.tool.ToolCallDecisions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.openai.responses.OpenAiResponsesChatOptions;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.TokenCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.tokenizer.TokenCountEstimator;
import org.springframework.ai.tool.ToolCallback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Spring AI 单回合模型和单批工具执行适配器。
 * 核心跳转：{@link AgentLoopPort} -> ChatModel/ToolCallingManager/SessionService。
 */
final class SpringAiAgentLoop implements AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> {

    private final SessionService sessionService;
    private final ToolCallingManager toolCallingManager;
    private final ChatModel chatModel;
    private final ChatModel summaryModel;
    private final OpenAiResponsesChatOptions chatOptions;
    private final TokenCountEstimator tokenEstimator = new JTokkitTokenCountEstimator();

    SpringAiAgentLoop(SessionService sessionService,
                      ToolCallingManager toolCallingManager,
                      ChatModel chatModel,
                      ChatModel summaryModel,
                      OpenAiResponsesChatOptions chatOptions) {
        this.sessionService = sessionService;
        this.toolCallingManager = toolCallingManager;
        this.chatModel = chatModel;
        this.summaryModel = summaryModel;
        this.chatOptions = chatOptions;
    }

    @Override
    public AgentModelTurn callModel(AgentModelInvocationCommand command) {
        AgentModelCall call = command.getCall();
        Consumer<AgentRunEvent> eventSink = command.getEventSink();
        String sessionId = call.request().sessionId();
        if (call.userInput() != null && !call.userInput().isBlank()) {
            sessionService.appendMessage(sessionId, new UserMessage(call.userInput()));
        }

        Prompt prompt = prompt(sessionId, call.systemPrompt());
        AtomicReference<ChatResponse> aggregated = new AtomicReference<>();
        StringBuilder pendingDelta = new StringBuilder();
        long[] lastDeltaAt = {System.currentTimeMillis()};
        eventSink.accept(AgentRunEvent.of(AgentEventType.MODEL_STARTED));
        try {
            new MessageAggregator()
                    .aggregate(chatModel.stream(prompt), aggregated::set)
                    .doOnNext(chunk -> bufferDelta(chunk, pendingDelta, lastDeltaAt, eventSink))
                    .blockLast();
            flushDelta(pendingDelta, lastDeltaAt, eventSink);
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.MODEL_REQUEST_FAILED, ex);
        }

        ChatResponse response = aggregated.get();
        AssistantMessage assistant = assistant(response);
        String responseHandle = appendAssistant(sessionId, assistant);
        List<AgentToolCall> toolCalls = toolCalls(assistant);
        List<String> awaiting = awaitingDecisionKeys(assistant);
        ModelFinishReason finishReason = finishReason(response);
        ModelUsage usage = usage(response);

        if (toolCalls.isEmpty() && finishReason == ModelFinishReason.STOP) {
            compact(sessionId, call.compactionTriggerTokens(), call.compactionRetainTokens());
        }
        return AgentModelTurn.builder()
                .responseHandle(responseHandle)
                .text(assistant.getText() == null ? "" : assistant.getText())
                .finishReason(finishReason)
                .toolCalls(toolCalls)
                .awaitingDecisionKeys(awaiting)
                .usage(usage)
                .build();
    }

    @Override
    public AgentModelTurn pausedTurn(AgentPausedTurnQuery query) {
        PausedToolResponse paused = pausedResponse(
                query.getRequest().sessionId(), query.getResponseHandle());
        return AgentModelTurn.builder()
                .responseHandle(query.getResponseHandle())
                .text("")
                .finishReason(ModelFinishReason.TOOL_CALLS)
                .toolCalls(toolCalls(paused.assistant()))
                .awaitingDecisionKeys(awaitingDecisionKeys(paused.assistant()))
                .usage(ModelUsage.empty())
                .build();
    }

    @Override
    public AgentToolExecutionResult executeTools(AgentToolInvocationCommand invocation) {
        AgentToolExecutionCommand command = invocation.getExecution();
        String sessionId = command.request().sessionId();
        PausedToolResponse paused = pausedResponse(sessionId, command.responseHandle());
        AssistantMessage assistant = paused.assistant();
        ChatResponse pausedResponse = paused.response();
        Prompt prompt = prompt(sessionId, null);
        ToolExecutionResult execution;
        try {
            if (command.decisions().isEmpty()) {
                execution = toolCallingManager.executeToolCalls(prompt, pausedResponse);
            } else {
                ToolCallDecisions decisions = ToolCallDecisions.of(command.decisions().stream()
                        .map(item -> item.allowed()
                                ? ToolCallDecision.allow(item.toolCallKey())
                                : ToolCallDecision.deny(
                                        item.toolCallKey(),
                                        item.reason() == null || item.reason().isBlank()
                                                ? ToolCallDecision.DEFAULT_DENY_MESSAGE
                                                : item.reason()))
                        .toArray(ToolCallDecision[]::new));
                execution = toolCallingManager.executeToolCalls(prompt, pausedResponse, decisions);
            }
        } catch (AgentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AgentException(AgentErrorCode.TOOL_EXECUTION_FAILED, ex);
        }

        appendToolResults(sessionId, execution.conversationHistory());
        return AgentToolExecutionResult.builder()
                .continuationHandle(command.responseHandle())
                .status(ToolExecutionStatus.SUCCESS)
                .toolCallCount(assistant.getToolCalls().size())
                .completedToolKeys(ToolCallDecisions.toolCallKeys(assistant))
                .summary("工具批次已完成")
                .build();
    }

    @Override
    public int estimatePromptTokens(PromptTokenEstimateQuery query) {
        return sessionService.getActiveMessages(query.getRequest().sessionId()).stream()
                .map(Message::getText)
                .filter(text -> text != null && !text.isEmpty())
                .mapToInt(tokenEstimator::estimate)
                .sum();
    }

    private Prompt prompt(String sessionId, String systemPrompt) {
        List<Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(new SystemMessage(systemPrompt));
        }
        messages.addAll(sessionService.getActiveMessages(sessionId));
        return new Prompt(messages, chatOptions);
    }

    private PausedToolResponse pausedResponse(String sessionId, String responseHandle) {
        SessionEvent pausedEvent = sessionService.getEvents(sessionId).stream()
                .filter(event -> responseHandle.equals(event.getId()))
                .findFirst()
                .orElseThrow(() -> new AgentException(AgentErrorCode.PAUSED_RESPONSE_MISSING));
        if (!(pausedEvent.getMessage() instanceof AssistantMessage assistant)
                || !assistant.hasToolCalls()) {
            throw new AgentException(AgentErrorCode.PAUSED_RESPONSE_INVALID);
        }
        return new PausedToolResponse(
                assistant, new ChatResponse(List.of(new Generation(assistant))));
    }

    private String appendAssistant(String sessionId, AssistantMessage assistant) {
        if ((assistant.getText() == null || assistant.getText().isBlank())
                && assistant.getToolCalls().isEmpty()) {
            return null;
        }
        String eventId = UUID.randomUUID().toString();
        sessionService.appendEvent(SessionEvent.builder()
                .id(eventId)
                .sessionId(sessionId)
                .message(assistant)
                .build());
        return eventId;
    }

    private void appendToolResults(String sessionId, List<Message> history) {
        List<ToolResponseMessage> results = new ArrayList<>();
        for (int index = history.size() - 1;
             index >= 0 && history.get(index) instanceof ToolResponseMessage;
             index--) {
            results.addFirst((ToolResponseMessage) history.get(index));
        }
        if (results.isEmpty()) {
            throw new AgentException(AgentErrorCode.TOOL_RESULT_MISSING);
        }
        for (ToolResponseMessage result : results) {
            sessionService.appendEvent(SessionEvent.builder()
                    .id(UUID.randomUUID().toString())
                    .sessionId(sessionId)
                    .message(result)
                    .build());
        }
    }

    private AssistantMessage assistant(ChatResponse response) {
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            return AssistantMessage.builder().content("").build();
        }
        return response.getResult().getOutput();
    }

    private List<AgentToolCall> toolCalls(AssistantMessage assistant) {
        List<String> keys = ToolCallDecisions.toolCallKeys(assistant);
        List<AgentToolCall> calls = new ArrayList<>();
        for (int index = 0; index < assistant.getToolCalls().size(); index++) {
            AssistantMessage.ToolCall call = assistant.getToolCalls().get(index);
            calls.add(new AgentToolCall(keys.get(index), call.name()));
        }
        return List.copyOf(calls);
    }

    private List<String> awaitingDecisionKeys(AssistantMessage assistant) {
        if (assistant.getToolCalls().isEmpty()) {
            return List.of();
        }
        List<String> keys = ToolCallDecisions.toolCallKeys(assistant);
        Map<String, ToolCallback> callbacks = new HashMap<>();
        List<ToolCallback> configured = chatOptions.getToolCallbacks();
        if (configured != null) {
            configured.forEach(callback -> callbacks.put(callback.getToolDefinition().name(), callback));
        }
        boolean requiresDecision = false;
        for (int index = 0; index < assistant.getToolCalls().size(); index++) {
            AssistantMessage.ToolCall call = assistant.getToolCalls().get(index);
            ToolCallback callback = callbacks.get(call.name());
            if (callback != null && callback.getToolMetadata().requiresConfirmation()) {
                requiresDecision = true;
                break;
            }
        }
        return requiresDecision ? List.copyOf(keys) : List.of();
    }

    private ModelFinishReason finishReason(ChatResponse response) {
        if (response == null || response.getResult() == null
                || response.getResult().getMetadata() == null) {
            return ModelFinishReason.UNKNOWN;
        }
        String reason = response.getResult().getMetadata().getFinishReason();
        if (reason == null) {
            return ModelFinishReason.UNKNOWN;
        }
        return switch (reason.toUpperCase()) {
            case "STOP" -> ModelFinishReason.STOP;
            case "LENGTH" -> ModelFinishReason.LENGTH;
            case "CONTENT_FILTER" -> ModelFinishReason.CONTENT_FILTER;
            case "TOOL_CALLS" -> ModelFinishReason.TOOL_CALLS;
            default -> ModelFinishReason.UNKNOWN;
        };
    }

    private ModelUsage usage(ChatResponse response) {
        if (response == null || response.getMetadata() == null || response.getMetadata().getUsage() == null) {
            return ModelUsage.empty();
        }
        var usage = response.getMetadata().getUsage();
        return new ModelUsage(
                usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens(), null);
    }

    private void bufferDelta(ChatResponse response,
                             StringBuilder pending,
                             long[] lastEmitAt,
                             Consumer<AgentRunEvent> eventSink) {
        if (response == null || response.getResult() == null) {
            return;
        }
        String text = response.getResult().getOutput().getText();
        if (text != null && !text.isEmpty()) {
            pending.append(text);
            long now = System.currentTimeMillis();
            if (pending.length() >= 2048 || now - lastEmitAt[0] >= 200) {
                flushDelta(pending, lastEmitAt, eventSink);
            }
        }
    }

    private void flushDelta(StringBuilder pending,
                            long[] lastEmitAt,
                            Consumer<AgentRunEvent> eventSink) {
        if (pending.isEmpty()) {
            return;
        }
        String text = pending.toString();
        pending.setLength(0);
        lastEmitAt[0] = System.currentTimeMillis();
        eventSink.accept(AgentRunEvent.of(AgentEventType.MODEL_DELTA, Map.of("text", text)));
    }

    private void compact(String sessionId, int triggerTokens, int retainTokens) {
        var summarizer = ChatModelSummarizer.builder(summaryModel)
                .systemPrompt("忠实、简洁地总结已经完成的会话轮次。")
                .overlapSize(2)
                .build();
        var trigger = TokenCountTrigger.builder()
                .threshold(triggerTokens)
                .tokenCountEstimator(tokenEstimator)
                .build();
        var strategy = WindowCompactionStrategy.builder()
                .tokenBudget(retainTokens)
                .tokenCountEstimator(tokenEstimator)
                .summarizer(summarizer)
                .build();
        sessionService.compact(sessionId, trigger, strategy);
    }

    @Getter
    @AllArgsConstructor
    @Accessors(fluent = true)
    private static final class PausedToolResponse {
        private final AssistantMessage assistant;
        private final ChatResponse response;
    }
}
