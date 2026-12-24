package com.lods.agent.support;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.messages.part.ToolCallPart;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class ScriptedChatModelTest {

    @Test
    void firstResponseIsRecognizedAsToolCall() {
        ChatResponse response = new ScriptedChatModel().call(new Prompt("hello"));

        assertThat(response.hasToolCalls()).isTrue();
        assertThat(response.getResult().getOutput().getToolCalls()).hasSize(1);
        assertThat(response.getResult().getOutput().getParts())
                .anyMatch(ToolCallPart.class::isInstance);
    }

    @Test
    void aggregatorPreservesToolCalls() {
        ChatResponse response = new ScriptedChatModel().call(new Prompt("hello"));
        AtomicReference<ChatClientResponse> aggregated = new AtomicReference<>();
        new ChatClientMessageAggregator().aggregateChatClientResponse(
                        Flux.just(new ChatClientResponse(response, Map.of())),
                        aggregated::set)
                .blockLast();

        assertThat(aggregated.get().chatResponse().hasToolCalls()).isTrue();
    }
}
