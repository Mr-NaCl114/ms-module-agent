package com.lods.agent.interfaces.assembler;

import com.lods.agent.application.model.approval.ApprovalDecision;
import com.lods.agent.application.model.approval.ApprovalResult;
import com.lods.agent.application.model.approval.GetApprovalQuery;
import com.lods.agent.application.model.approval.ResolveApprovalCommand;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventStreamQuery;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.interfaces.model.approval.ApprovalResolveInput;
import com.lods.agent.interfaces.model.approval.ApprovalView;
import com.lods.agent.interfaces.model.approval.DecisionItemRequest;
import com.lods.agent.interfaces.model.run.RunAccessInput;
import com.lods.agent.interfaces.model.run.RunEventView;
import com.lods.agent.interfaces.model.run.RunStreamInput;
import com.lods.agent.interfaces.model.run.RunView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = ProviderInterfaceAssembler.class)
public interface RunInterfaceAssembler {
    RunQuery toQuery(RunAccessInput source);

    RunEventStreamQuery toEventQuery(RunStreamInput source);

    GetApprovalQuery toApprovalQuery(RunAccessInput source);

    @Mapping(target = "approvalVersion", source = "request.approvalVersion")
    @Mapping(target = "decisions", source = "request.decisions")
    @Mapping(target = "providerCredential", source = "request.providerKeyEnvelope")
    ResolveApprovalCommand toCommand(ApprovalResolveInput source);

    ApprovalDecision toDecision(DecisionItemRequest source);

    RunView toView(RunResult source);

    ApprovalView toView(ApprovalResult source);

    RunEventView toView(RunEventResult source);
}
