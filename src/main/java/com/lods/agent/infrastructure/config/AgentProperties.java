package com.lods.agent.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Agent 模块运行配置属性，外部配置只通过该类进入基础设施适配层。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "ms.agent")
public class AgentProperties {

    private Duration runEventRetention = Duration.ofHours(24);
    private Duration sseHeartbeatInterval = Duration.ofSeconds(15);
    private ExecutorProperties executor = new ExecutorProperties();
    private DefinitionProperties definition = new DefinitionProperties();

    @Getter
    @Setter
    public static class ExecutorProperties {
        private int coreSize = 2;
        private int maxSize = 8;
        private int queueCapacity = 64;
    }

    @Getter
    @Setter
    public static class DefinitionProperties {
        private String agentCode = "math-assistant";
        private String systemPrompt = "你是 MathStreak 的数学学习助手。";
        private String toolPrompt = "只使用工具返回的事实，不得编造工具结果。";
        private Boolean demoToolEnabled = true;
    }
}
