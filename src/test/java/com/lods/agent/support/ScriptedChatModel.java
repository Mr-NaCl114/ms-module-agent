package com.lods.agent.support;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.metadata.FinishReasonCategory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

/**
 * 测试用确定性 ChatModel：首轮请求测试桩工具，收到工具结果后返回最终文本。
 */
public class ScriptedChatModel implements ChatModel {

    private final boolean requestTool;

    public ScriptedChatModel() {
        this(true);
    }

    public ScriptedChatModel(boolean requestTool) {
        this.requestTool = requestTool;
    }

    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().build();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        return responseFor(prompt);
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.just(responseFor(prompt));
    }

    private ChatResponse responseFor(Prompt prompt) {
        if (!requestTool) {
            return textResponse("直接回答", FinishReasonCategory.COMPLETED, "stop");
        }
        boolean hasToolResult = prompt.getInstructions().stream()
                .anyMatch(message -> message instanceof ToolResponseMessage);
        if (hasToolResult) {
            return textResponse("工具返回：hello", FinishReasonCategory.COMPLETED, "stop");
        }
        AssistantMessage.ToolCall toolCall = new AssistantMessage.ToolCall(
                "call_1",
                "function",
                TestEchoTool.TOOL_NAME,
                "{\"text\":\"hello\"}");
        AssistantMessage assistant = AssistantMessage.builder()
                .content("")
                .toolCalls(List.of(toolCall))
                .build();
        ChatGenerationMetadata generationMetadata = ChatGenerationMetadata.builder()
                .finishReason("tool_calls")
                .finishReasonCategory(FinishReasonCategory.TOOL_CALL)
                .build();
        return response(new Generation(assistant, generationMetadata));
    }

    private ChatResponse textResponse(
            String text,
            FinishReasonCategory category,
            String finishReason) {
        AssistantMessage assistant = AssistantMessage.builder().content(text).build();
        ChatGenerationMetadata generationMetadata = ChatGenerationMetadata.builder()
                .finishReason(finishReason)
                .finishReasonCategory(category)
                .build();
        return response(new Generation(assistant, generationMetadata));
    }

    private ChatResponse response(Generation generation) {
        ChatResponseMetadata metadata = ChatResponseMetadata.builder()
                .id(UUID.randomUUID().toString())
                .model("scripted-model")
                .usage(new DefaultUsage(10, 5, 15))
                .build();
        return new ChatResponse(List.of(generation), metadata);
    }
}
