package com.lods.agent.infrastructure.config;

import com.lods.agent.core.engine.AgentExecutionEngine;
import com.lods.agent.core.engine.CompletionPolicy;
import com.lods.agent.core.port.AgentModelInvocationPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Agent 基础设施装配：受管执行线程池与纯内核 Bean。
 */
@Configuration
public class AgentRuntimeConfiguration {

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
            CompletionPolicy completionPolicy) {
        return new AgentExecutionEngine(modelInvocationPort, completionPolicy);
    }

}
