package com.lods.agent.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "ms.agent")
public class AgentProperties {
    private Duration sessionTtl = Duration.ofDays(30);
    private Duration runEventRetention = Duration.ofHours(24);
    private Duration runDeadline = Duration.ofMinutes(10);
    private Duration leaseDuration = Duration.ofSeconds(90);
    private Duration heartbeatInterval = Duration.ofSeconds(15);
    private Duration approvalTtl = Duration.ofMinutes(10);
    private int maxModelCalls = 8;
    private int maxToolCalls = 16;
    private int maxToolResultChars = 12_000;
    private double contextTriggerRatio = 0.70;
    private double contextRetainRatio = 0.30;
    private int maxConcurrency = 4;
    private Provider provider = new Provider();

    @Getter
    @Setter
    public static class Provider {
        private List<String> allowedHosts = new ArrayList<>();
        private boolean enforcePrivateIpBlock = true;
        private boolean allowHttpForTests;
    }

}
