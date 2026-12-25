package com.lods.agent.domain.model.run;

import lombok.*;

import java.time.Instant;

/**
 * 后台执行者领取 ACCEPTED 运行的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentRunClaimCommand {
    private String runId;
    private String ownerInstance;
    private Instant leaseUntil;
    private Instant occurredAt;
}
