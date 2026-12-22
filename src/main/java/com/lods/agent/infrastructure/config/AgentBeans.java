package com.lods.agent.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.core.context.TokenCounterPort;
import com.lods.agent.core.engine.AgentKernel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.Executor;

@Configuration
public class AgentBeans {

    @Bean
    public AgentKernel agentKernel(TokenCounterPort tokenCounterPort) {
        return new AgentKernel(tokenCounterPort);
    }

    @Bean
    public AgentRuntimeIdentity agentRuntimeIdentity() {
        return new AgentRuntimeIdentity(UUID.randomUUID().toString());
    }

    @Bean
    public Clock agentClock() {
        return Clock.systemUTC();
    }

    @Bean
    public ObjectMapper springAiObjectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean("agentTaskExecutor")
    public Executor agentTaskExecutor(AgentProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.getMaxConcurrency());
        executor.setMaxPoolSize(properties.getMaxConcurrency());
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("agent-run-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(20);
        executor.initialize();
        return executor;
    }

    @Getter
    @AllArgsConstructor
    @Accessors(fluent = true)
    public static class AgentRuntimeIdentity {
        private final String instanceId;
    }
}
