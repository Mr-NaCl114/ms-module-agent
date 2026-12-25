package com.lods.agent.interfaces.sse;

import org.apache.commons.lang3.ObjectUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * SSE 投影相关外部配置引用。
 */
@ConfigurationProperties(prefix = "ms.agent")
public record AgentSseProperties(Duration sseHeartbeatInterval) {

    public AgentSseProperties {
        if (ObjectUtils.isEmpty(sseHeartbeatInterval)) {
            sseHeartbeatInterval = Duration.ofSeconds(15);
        }
    }
}
