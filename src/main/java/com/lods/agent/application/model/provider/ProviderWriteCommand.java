package com.lods.agent.application.model.provider;

import com.lods.agent.domain.model.provider.ReasoningEffort;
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
public class ProviderWriteCommand {
    private String name;
    private String baseUrl;
    private String model;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    private ReasoningEffort reasoningEffort;
    private Boolean enabled;
    private ProviderCredential providerCredential;
}
