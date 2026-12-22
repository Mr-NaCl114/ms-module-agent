package com.lods.agent.infrastructure.model.approval;

import com.lods.agent.infrastructure.model.approval.AgentApprovalRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentApprovalCommand {
    private AgentApprovalRow row;
}
