package com.lods.agent.domain.model.approval;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentApproval {
    private String id;
    private String runId;
    private String pausedSessionEventId;
    private String toolCallKeysJson;
    private String decisionsJson;
    private String status;
    private Integer version;
    private String idempotencyKey;
    private String decisionHash;
    private LocalDateTime expiresAt;
    private LocalDateTime resolvedAt;
    private Long resolvedByUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
