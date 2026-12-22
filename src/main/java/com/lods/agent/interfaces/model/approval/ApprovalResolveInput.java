package com.lods.agent.interfaces.model.approval;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalResolveInput {
    private Long userId;
    private String runId;
    private String idempotencyKey;
    private DecisionRequest request;
}
