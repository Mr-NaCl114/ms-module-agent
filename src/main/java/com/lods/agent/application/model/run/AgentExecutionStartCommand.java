package com.lods.agent.application.model.run;

import com.lods.agent.application.model.provider.ProviderCredential;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentExecutionStartCommand {
    private String runId;
    private ProviderCredential providerCredential;
}
