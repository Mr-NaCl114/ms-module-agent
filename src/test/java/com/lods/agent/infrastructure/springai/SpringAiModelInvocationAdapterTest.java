package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.support.ScriptedChatModel;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.DefaultAroundAdvisorChain;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SpringAiModelInvocationAdapterTest {

    @Test
    void executesDemoToolLoopThroughChatClientAdvisors() {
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
        SpringAiModelInvocationAdapter adapter = new SpringAiModelInvocationAdapter(chatClient);
        assertThat(advisorsFor(chatClient))
                .anyMatch(ToolCallingAdvisor.class::isInstance);
        List<AgentCoreEvent> events = new ArrayList<>();

        AgentModelResponse response = adapter.invoke(AgentModelInvocationCommand.builder()
                .sessionId("test-session")
                .runId("test-run")
                .systemPrompt("system")
                .userInput("请调用工具")
                .demoToolEnabled(true)
                .eventSink(events::add)
                .build());

        assertThat(response.getFinishReason()).isEqualTo(AgentModelFinishReason.COMPLETED);
        assertThat(response.getText()).isEqualTo("工具返回：hello");
        assertThat(events).extracting(AgentCoreEvent::getType)
                .contains(AgentCoreEventType.TOOL_STARTED, AgentCoreEventType.TOOL_COMPLETED);
    }

    private List<?> advisorsFor(ChatClient chatClient) {
        try {
            var request = chatClient.prompt().user("inspect");
            Method buildAdvisorChain =
                    request.getClass().getDeclaredMethod("buildAdvisorChain");
            buildAdvisorChain.setAccessible(true);
            DefaultAroundAdvisorChain chain =
                    (DefaultAroundAdvisorChain) buildAdvisorChain.invoke(request);
            return chain.getStreamAdvisors();
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("无法读取 ChatClient Advisor 链", exception);
        }
    }
}
