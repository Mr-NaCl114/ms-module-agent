package com.lods.agent.application.model.approval;

import com.lods.agent.application.model.provider.ProviderCredential;
import com.lods.agent.application.model.run.RunResult;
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
public class ResumeAcceptanceResult {
    private RunResult run;
    private List<ApprovalDecision> decisions;
    private ProviderCredential providerCredential;
    private String idempotencyKey;
    private String pausedSessionEventId;
    private boolean resumeRequired;
}
