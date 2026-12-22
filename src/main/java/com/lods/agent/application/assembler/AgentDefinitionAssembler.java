package com.lods.agent.application.assembler;

import com.lods.agent.application.model.definition.AgentDefinitionResult;
import com.lods.agent.application.model.definition.UpdateAgentDefinitionCommand;
import com.lods.agent.domain.model.definition.AgentDefinition;
import com.lods.agent.domain.model.definition.UpsertAgentDefinitionCommand;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentDefinitionAssembler {
    AgentDefinitionResult toResult(AgentDefinition entity);

    UpsertAgentDefinitionCommand toCommand(UpdateAgentDefinitionCommand source);
}
