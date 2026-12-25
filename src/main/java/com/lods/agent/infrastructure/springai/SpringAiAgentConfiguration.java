package com.lods.agent.infrastructure.springai;

import com.lods.beans.tool.FunctionToolRegistrar;
import com.lods.beans.tool.FunctionToolTemplate;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Spring AI 运行时装配：保留 SessionAdvisors，工具调用 Advisor 使用框架自动配置。
 */
@Configuration
public class SpringAiAgentConfiguration {

    @Bean
    public FunctionToolRegistrar functionToolRegistrar(
            List<FunctionToolTemplate<?, ?>> toolTemplates) {
        return new FunctionToolRegistrar(toolTemplates);
    }

    @Bean
    public ChatClient agentChatClient(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService) {
        return chatClientBuilder
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .sessionIdInToolContext(true)
                        .build())
                .build();
    }
}
