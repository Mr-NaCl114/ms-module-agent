package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.core.model.model.AgentModelUsage;
import com.lods.agent.core.port.AgentModelInvocationPort;
import com.lods.agent.infrastructure.model.tool.DemoEchoRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Spring AI ChatClient 适配器：复用 SessionAdvisors 与默认 ToolCallingAdvisor，
 * 只把供应商流映射为内核事件和结构化结果。
 */
@Component
@RequiredArgsConstructor
public class SpringAiModelInvocationAdapter implements AgentModelInvocationPort {

    private static final Duration STREAM_TIMEOUT = Duration.ofMinutes(2);

    private final ChatClient chatClient;

    @Override
    public AgentModelResponse invoke(AgentModelInvocationCommand command) {
        var request = chatClient.prompt()
                .system(command.getSystemPrompt())
                .user(command.getUserInput())
                    .advisors(SessionAdvisors.session(command.getSessionId()));
        if (Boolean.TRUE.equals(command.getDemoToolEnabled())) {
            request.tools(demoEchoCallback(command));
        }

        AtomicReference<ChatClientResponse> aggregated = new AtomicReference<>();
        new ChatClientMessageAggregator().aggregateChatClientResponse(
                        request.stream()
                                .chatClientResponse()
                                .doOnNext(response -> emitTextDelta(command, response)),
                        aggregated::set)
                .blockLast(STREAM_TIMEOUT);

        ChatClientResponse finalResponse = aggregated.get();
        if (finalResponse == null || finalResponse.chatResponse() == null) {
            return AgentModelResponse.builder()
                    .text("")
                    .finishReason(AgentModelFinishReason.OTHER)
                    .detail("模型未返回有效响应")
                    .build();
        }
        return toModelResponse(finalResponse.chatResponse());
    }

    private ToolCallback demoEchoCallback(AgentModelInvocationCommand command) {
        DemoEchoFunction function =
                new DemoEchoFunction(command.getSessionId(), command.getRunId(), command.getEventSink());
        return FunctionToolCallback.builder("demo_echo", function)
                .description("只读回显工具，接收 text 并返回截断后的结构化文本结果。")
                .inputType(DemoEchoRequest.class)
                .build();
    }

    private void emitTextDelta(
            AgentModelInvocationCommand command,
            ChatClientResponse response) {
        if (command.getEventSink() == null || response.chatResponse() == null) {
            return;
        }
        for (var generation : response.chatResponse().getResults()) {
            String text = generation.getOutput() == null ? null : generation.getOutput().getText();
            if (text == null || text.isEmpty()) {
                continue;
            }
            command.getEventSink().emit(AgentCoreEvent.builder()
                    .sessionId(command.getSessionId())
                    .runId(command.getRunId())
                    .type(AgentCoreEventType.MODEL_TEXT_DELTA)
                    .occurredAt(Instant.now())
                    .delta(text)
                    .build());
        }
    }

    private AgentModelResponse toModelResponse(ChatResponse response) {
        if (response.getResult() == null || response.getResult().getOutput() == null) {
            return AgentModelResponse.builder()
                    .text("")
                    .finishReason(AgentModelFinishReason.OTHER)
                    .detail("模型响应缺少输出")
                    .build();
        }
        String text = response.getResult().getOutput().getText();
        String category = response.getResult().getMetadata() == null
                || response.getResult().getMetadata().getFinishReasonCategory() == null
                ? "OTHER"
                : response.getResult().getMetadata().getFinishReasonCategory().name();
        AgentModelFinishReason finishReason = switch (category) {
            case "COMPLETED" -> AgentModelFinishReason.COMPLETED;
            case "TRUNCATED" -> AgentModelFinishReason.TRUNCATED;
            case "FILTERED" -> AgentModelFinishReason.FILTERED;
            default -> AgentModelFinishReason.OTHER;
        };
        return AgentModelResponse.builder()
                .text(text == null ? "" : text)
                .finishReason(finishReason)
                .usage(toUsage(response))
                .detail(finishReason == AgentModelFinishReason.OTHER
                        ? "finishReasonCategory=" + category
                        : null)
                .build();
    }

    private AgentModelUsage toUsage(ChatResponse response) {
        if (response.getMetadata() == null || response.getMetadata().getUsage() == null) {
            return null;
        }
        var usage = response.getMetadata().getUsage();
        Integer prompt = usage.getPromptTokens();
        Integer completion = usage.getCompletionTokens();
        Integer total = usage.getTotalTokens();
        if (total == null && prompt != null && completion != null) {
            total = prompt + completion;
        }
        return AgentModelUsage.builder()
                .promptTokens(prompt)
                .completionTokens(completion)
                .totalTokens(total)
                .build();
    }
}
