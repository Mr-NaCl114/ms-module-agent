package com.lods.agent.application.model.approval;

import com.lods.agent.application.model.provider.ProviderCredential;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveApprovalCommand {
    private Long userId;
    private String runId;
    private String idempotencyKey;
    private Integer approvalVersion;
    private List<ApprovalDecision> decisions;
    private ProviderCredential providerCredential;
}
