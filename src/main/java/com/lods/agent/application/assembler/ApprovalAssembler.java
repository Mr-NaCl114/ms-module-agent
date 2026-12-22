package com.lods.agent.application.assembler;

import com.lods.agent.application.model.approval.ApprovalDecision;
import com.lods.agent.application.model.approval.ApprovalResult;
import com.lods.agent.application.model.provider.ProviderCredential;
import com.lods.agent.core.model.tool.ToolDecisionCommand;
import com.lods.agent.domain.model.approval.AgentApproval;
import com.lods.agent.domain.model.provider.ProviderCredentialEnvelope;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ApprovalAssembler {
    @Mapping(target = "toolCallKeys", ignore = true)
    ApprovalResult toResult(AgentApproval source);

    ToolDecisionCommand toCore(ApprovalDecision source);

    List<ToolDecisionCommand> toCore(List<ApprovalDecision> sources);

    ProviderCredentialEnvelope toDomain(ProviderCredential source);
}
