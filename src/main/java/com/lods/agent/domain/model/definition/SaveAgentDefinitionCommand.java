package com.lods.agent.domain.model.definition;

import com.lods.agent.domain.model.definition.AgentDefinition;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAgentDefinitionCommand {
    private AgentDefinition definition;
}
