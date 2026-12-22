package com.lods.agent.domain.model.approval;

import com.lods.agent.domain.model.approval.AgentApproval;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAgentApprovalCommand {
    private AgentApproval approval;
}
