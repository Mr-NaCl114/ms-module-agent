package com.lods.agent.infrastructure.model.definition;

import com.lods.agent.infrastructure.model.definition.AgentDefinitionRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentDefinitionCommand {
    private AgentDefinitionRow row;
}
