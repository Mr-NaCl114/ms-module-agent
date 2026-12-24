package com.lods.agent.infrastructure.springai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring AI 运行时装配：显式注册唯一的 ToolCallingAdvisor 与 SessionAdvisors。
 */
@Configuration
public class SpringAiAgentConfiguration {

    @Bean
    public ChatClient agentChatClient(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService,
            ToolCallingManager toolCallingManager) {
        List<Advisor> advisors = new ArrayList<>(SessionAdvisors.builder(sessionService).build());
        advisors.add(ToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .build());
        return chatClientBuilder
                .defaultAdvisors(advisors)
                .build();
    }
}
