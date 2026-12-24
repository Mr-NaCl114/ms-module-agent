package com.lods.agent.domain.model.session;

import lombok.*;

/**
 * 释放会话活动运行槽的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class ReleaseAgentRunCommand {
    private String sessionId;
    private String runId;
}
