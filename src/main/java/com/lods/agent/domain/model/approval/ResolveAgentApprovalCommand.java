package com.lods.agent.domain.model.approval;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveAgentApprovalCommand {
    private String runId;
    private Integer expectedVersion;
    private String idempotencyKey;
    private String decisionHash;
    private String decisionsJson;
    private Long resolvedByUserId;
    private LocalDateTime now;
}
