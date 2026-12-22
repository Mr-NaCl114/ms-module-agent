package com.lods.agent.application.model.run;

import com.lods.agent.application.model.approval.ApprovalDecision;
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
public class AgentExecutionResumeCommand {
    private String runId;
    private List<ApprovalDecision> decisions;
    private ProviderCredential providerCredential;
    private String decisionIdempotencyKey;
    private String pausedSessionEventId;
}
