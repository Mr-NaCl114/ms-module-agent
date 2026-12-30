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

    /**
     *  线程配置
     */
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
        private String agentCode = "SvmMath Solution";
        private String systemPrompt = "";
        private String toolPrompt = "";
    }
}
