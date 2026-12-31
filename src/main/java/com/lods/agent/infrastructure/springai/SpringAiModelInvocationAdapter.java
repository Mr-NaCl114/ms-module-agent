package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.core.model.model.AgentModelUsage;
import com.lods.agent.core.port.AgentModelInvocationPort;
import com.lods.beans.tool.FunctionToolRegistrar;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Spring AI ChatClient 适配器：复用 SessionAdvisors 与默认 ToolCallingAdvisor，
 * 只把供应商流映射为内核事件和结构化结果。
 */
@Component
@RequiredArgsConstructor
public class SpringAiModelInvocationAdapter implements AgentModelInvocationPort {

    private static final Duration STREAM_TIMEOUT = Duration.ofMinutes(2);

    public static final String SESSION_ID_KEY = "agent.sessionId";
    public static final String RUN_ID_KEY = "agent.runId";
    public static final String EVENT_SINK_KEY = "agent.eventSink";

    private final ChatClient chatClient;
    private final FunctionToolRegistrar functionToolRegistrar;
    private final Clock clock;

    @Override
    public AgentModelResponse invoke(AgentModelInvocationCommand command) {
        var request = chatClient.prompt()
                .system(command.getSystemPrompt())
                .user(command.getUserInput())
                .advisors(SessionAdvisors.session(command.getSessionId()))
                .tools(eventAwareToolProvider())
                .toolContext(toolContext(command));

        AtomicReference<ChatClientResponse> aggregated = new AtomicReference<>();
        new ChatClientMessageAggregator().aggregateChatClientResponse(
                        request.stream()
                                .chatClientResponse()
                                .doOnNext(response -> emitTextDelta(command, response)),
                        aggregated::set)
                .blockLast(STREAM_TIMEOUT);

        ChatClientResponse finalResponse = aggregated.get();
        if (ObjectUtils.isEmpty(finalResponse)
                || ObjectUtils.isEmpty(finalResponse.chatResponse())) {
            return AgentModelResponse.builder()
                    .text("")
                    .finishReason(AgentModelFinishReason.OTHER)
                    .detail("模型未返回有效响应")
                    .build();
        }
        return toModelResponse(finalResponse.chatResponse());
    }

    private ToolCallbackProvider eventAwareToolProvider() {
        return () -> Arrays.stream(functionToolRegistrar.getToolCallbacks())
                .map(callback -> new EventAwareToolCallback(callback, clock))
                .toArray(ToolCallback[]::new);
    }

    private Map<String, Object> toolContext(AgentModelInvocationCommand command) {
        Map<String, Object> toolContext = new HashMap<>();
        toolContext.put(SESSION_ID_KEY, command.getSessionId());
        toolContext.put(RUN_ID_KEY, command.getRunId());
        if (ObjectUtils.isNotEmpty(command.getEventSink())) {
            toolContext.put(EVENT_SINK_KEY, command.getEventSink());
        }
        return toolContext;
    }

    private void emitTextDelta(
            AgentModelInvocationCommand command,
            ChatClientResponse response) {
        if (!ObjectUtils.allNotNull(command.getEventSink(), response.chatResponse())) {
            return;
        }
        for (var generation : response.chatResponse().getResults()) {
            String text = ObjectUtils.isEmpty(generation.getOutput())
                    ? null
                    : generation.getOutput().getText();
            if (StringUtils.isEmpty(text)) {
                continue;
            }
            command.getEventSink().emit(AgentCoreEvent.builder()
                    .sessionId(command.getSessionId())
                    .runId(command.getRunId())
                    .type(AgentCoreEventType.MODEL_TEXT_DELTA)
                    .occurredAt(clock.instant())
                    .delta(text)
                    .build());
        }
    }

    private AgentModelResponse toModelResponse(ChatResponse response) {
        if (ObjectUtils.isEmpty(response.getResult())
                || ObjectUtils.isEmpty(response.getResult().getOutput())) {
            return AgentModelResponse.builder()
                    .text("")
                    .finishReason(AgentModelFinishReason.OTHER)
                    .detail("模型响应缺少输出")
                    .build();
        }
        String text = response.getResult().getOutput().getText();
        String category = ObjectUtils.isEmpty(response.getResult().getMetadata())
                || ObjectUtils.isEmpty(
                response.getResult().getMetadata().getFinishReasonCategory())
                ? "OTHER"
                : response.getResult().getMetadata().getFinishReasonCategory().name();
        AgentModelFinishReason finishReason = switch (category) {
            case "COMPLETED" -> AgentModelFinishReason.COMPLETED;
            case "TRUNCATED" -> AgentModelFinishReason.TRUNCATED;
            case "FILTERED" -> AgentModelFinishReason.FILTERED;
            default -> AgentModelFinishReason.OTHER;
        };
        return AgentModelResponse.builder()
                .text(StringUtils.defaultString(text))
                .finishReason(finishReason)
                .usage(toUsage(response))
                .detail(finishReason == AgentModelFinishReason.OTHER
                        ? "finishReasonCategory=" + category
                        : null)
                .build();
    }

    private AgentModelUsage toUsage(ChatResponse response) {
        if (ObjectUtils.isEmpty(response.getMetadata())
                || ObjectUtils.isEmpty(response.getMetadata().getUsage())) {
            return null;
        }
        var usage = response.getMetadata().getUsage();
        Integer prompt = usage.getPromptTokens();
        Integer completion = usage.getCompletionTokens();
        Integer total = usage.getTotalTokens();
        if (ObjectUtils.isEmpty(total)
                && ObjectUtils.allNotNull(prompt, completion)) {
            total = prompt + completion;
        }
        return AgentModelUsage.builder()
                .promptTokens(prompt)
                .completionTokens(completion)
                .totalTokens(total)
                .build();
    }
}

/**
 *
 *     676767      676767
 *   67                  67
 *   67                  67
 *     676767
 *   67      67          67
 *   67      67          67
 *     676767            67
 *
 */
