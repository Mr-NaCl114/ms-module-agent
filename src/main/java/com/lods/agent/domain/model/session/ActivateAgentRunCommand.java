package com.lods.agent.domain.model.session;

import lombok.*;

import java.time.Instant;

/**
 * 占用会话唯一活动运行槽的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class ActivateAgentRunCommand {
    private String sessionId;
    private Long ownerUserId;
    private String runId;
    private Instant occurredAt;
}
