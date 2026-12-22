package com.lods.agent.interfaces.assembler;

import com.lods.agent.application.model.definition.AgentDefinitionResult;
import com.lods.agent.application.model.definition.UpdateAgentDefinitionCommand;
import com.lods.agent.interfaces.model.definition.AgentDefinitionUpdateRequest;
import com.lods.agent.interfaces.model.definition.AgentDefinitionView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentDefinitionInterfaceAssembler {
    @Mapping(target = "now", ignore = true)
    UpdateAgentDefinitionCommand toCommand(AgentDefinitionUpdateRequest source);

    AgentDefinitionView toView(AgentDefinitionResult source);
}
