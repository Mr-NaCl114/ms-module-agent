package com.lods.agent.infrastructure.model.provider;

import com.lods.agent.infrastructure.model.provider.AgentModelProviderRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentProviderCommand {
    private AgentModelProviderRow row;
}
