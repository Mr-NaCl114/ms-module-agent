package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.support.ScriptedChatModel;
import com.lods.agent.support.TestEchoTool;
import com.lods.beans.tool.FunctionToolRegistrar;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SpringAiModelInvocationAdapterTest {

    @Test
    void invokesChatClientWithoutAnyProductionToolBeans() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-24T10:20:30Z"),
                ZoneOffset.UTC);
        SessionService sessionService = DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
        ChatClient chatClient = ChatClient.builder(
                        new ScriptedChatModel(false),
                        ObservationRegistry.NOOP,
                        null,
                        null,
                        ToolCallingAdvisor.builder()
                                .toolCallingManager(ToolCallingManager.builder().build()))
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
        FunctionToolRegistrar registrar = new FunctionToolRegistrar(List.of());
        SpringAiModelInvocationAdapter adapter =
                new SpringAiModelInvocationAdapter(chatClient, registrar, clock);

        AgentModelResponse response = adapter.invoke(AgentModelInvocationCommand.builder()
                .sessionId("test-session")
                .runId("test-run")
                .systemPrompt("system")
                .userInput("直接回答")
                .eventSink(event -> {
                })
                .build());

        assertThat(registrar.getToolCallbacks()).isEmpty();
        assertThat(response.getFinishReason()).isEqualTo(AgentModelFinishReason.COMPLETED);
        assertThat(response.getText()).isEqualTo("直接回答");
    }

    @Test
    void executesTestToolLoopThroughChatClientAdvisors() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-24T10:20:30Z"),
                ZoneOffset.UTC);
        SessionService sessionService = DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
        ToolCallingManager manager = ToolCallingManager.builder().build();
        ChatClient chatClient = ChatClient.builder(
                        new ScriptedChatModel(),
                        ObservationRegistry.NOOP,
                        null,
                        null,
                        ToolCallingAdvisor.builder().toolCallingManager(manager))
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
        TestEchoTool testEchoTool = new TestEchoTool();
        FunctionToolRegistrar registrar =
                new FunctionToolRegistrar(List.of(testEchoTool));
        SpringAiModelInvocationAdapter adapter =
                new SpringAiModelInvocationAdapter(
                        chatClient,
                        registrar,
                        clock);
        List<AgentCoreEvent> events = new ArrayList<>();

        AgentModelResponse response = adapter.invoke(AgentModelInvocationCommand.builder()
                .sessionId("test-session")
                .runId("test-run")
                .systemPrompt("system")
                .userInput("请调用工具")
                .eventSink(events::add)
                .build());

        assertThat(registrar.getToolCallbacks())
                .extracting(callback -> callback.getToolDefinition().name())
                .containsExactly(TestEchoTool.TOOL_NAME);
        assertThat(response.getFinishReason()).isEqualTo(AgentModelFinishReason.COMPLETED);
        assertThat(response.getText()).isEqualTo("工具返回：hello");
        assertThat(events).extracting(AgentCoreEvent::getType)
                .contains(AgentCoreEventType.TOOL_STARTED, AgentCoreEventType.TOOL_COMPLETED);
        assertThat(events).allSatisfy(event ->
                assertThat(event.getOccurredAt().getNano()).isZero());
        assertThat(events).filteredOn(event ->
                        event.getType() == AgentCoreEventType.TOOL_STARTED
                                || event.getType() == AgentCoreEventType.TOOL_COMPLETED)
                .allSatisfy(event -> {
                    assertThat(event.getSessionId()).isEqualTo("test-session");
                    assertThat(event.getRunId()).isEqualTo("test-run");
                    assertThat(event.getToolName()).isEqualTo(TestEchoTool.TOOL_NAME);
                    assertThat(event.getToolCallId()).startsWith("tool-");
                });
        assertThat(events).filteredOn(event ->
                        event.getType() == AgentCoreEventType.TOOL_STARTED
                                || event.getType() == AgentCoreEventType.TOOL_COMPLETED)
                .extracting(AgentCoreEvent::getToolCallId)
                .containsOnly(events.stream()
                        .filter(event -> event.getType() == AgentCoreEventType.TOOL_STARTED)
                        .findFirst()
                        .orElseThrow()
                        .getToolCallId());
        assertThat(events).filteredOn(event ->
                        event.getType() == AgentCoreEventType.TOOL_COMPLETED)
                .singleElement()
                .satisfies(event -> assertThat(event.getToolResult()).contains("hello"));
    }
}
