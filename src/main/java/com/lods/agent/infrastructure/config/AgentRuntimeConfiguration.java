package com.lods.agent.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.core.engine.AgentExecutionEngine;
import com.lods.agent.core.engine.CompletionPolicy;
import com.lods.agent.core.port.AgentModelInvocationPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Clock;
import java.time.Duration;

/**
 * Agent 基础设施装配：受管执行线程池与纯内核 Bean。
 */
@Configuration
public class AgentRuntimeConfiguration {

    @Bean
    public ObjectMapper agentObjectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean
    public Clock agentClock() {
        return Clock.tick(Clock.systemUTC(), Duration.ofSeconds(1));
    }

    @Bean("agentTaskExecutor")
    @Primary
    public TaskExecutor agentTaskExecutor(AgentProperties properties) {
        AgentProperties.ExecutorProperties executorProperties = properties.getExecutor();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(executorProperties.getCoreSize());
        executor.setMaxPoolSize(executorProperties.getMaxSize());
        executor.setQueueCapacity(executorProperties.getQueueCapacity());
        executor.setThreadNamePrefix("agent-run-");
        executor.initialize();
        return executor;
    }

    @Bean
    public CompletionPolicy completionPolicy() {
        return new CompletionPolicy();
    }

    @Bean
    public AgentExecutionEngine agentExecutionEngine(
            AgentModelInvocationPort modelInvocationPort,
            CompletionPolicy completionPolicy,
            Clock clock) {
        return new AgentExecutionEngine(modelInvocationPort, completionPolicy, clock);
    }
}
