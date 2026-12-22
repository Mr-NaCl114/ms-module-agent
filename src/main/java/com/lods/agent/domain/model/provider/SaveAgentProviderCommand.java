package com.lods.agent.domain.model.provider;

import com.lods.agent.domain.model.provider.AgentModelProvider;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAgentProviderCommand {
    private AgentModelProvider provider;
}
