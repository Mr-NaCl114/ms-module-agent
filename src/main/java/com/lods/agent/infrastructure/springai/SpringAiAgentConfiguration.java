package com.lods.agent.infrastructure.springai;

import com.lods.agent.infrastructure.config.AgentProperties;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallConfirmationPolicy;
import org.springframework.ai.model.tool.ToolCallLimitBehavior;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAiAgentConfiguration {

    @Bean
    public ToolCallingManager toolCallingManager(ObservationRegistry observationRegistry,
                                                 AgentProperties properties) {
        return DefaultToolCallingManager.builder()
                .observationRegistry(observationRegistry)
                .toolCallConfirmationPolicy(ToolCallConfirmationPolicy.fromToolMetadata())
                .maxTotalToolCalls(properties.getMaxToolCalls())
                .onLimitExceeded(ToolCallLimitBehavior.THROW)
                .build();
    }
}
