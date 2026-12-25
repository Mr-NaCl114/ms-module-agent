package com.lods.agent.domain.model.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 释放会话活动运行槽的领域命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseAgentRunCommand {
    private String sessionId;
    private String runId;
    private Instant occurredAt;
}
