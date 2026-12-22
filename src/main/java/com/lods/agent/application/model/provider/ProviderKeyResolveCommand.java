package com.lods.agent.application.model.provider;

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
public class ProviderKeyResolveCommand {
    private Long providerId;
    private Long userId;
    private ProviderCredential providerCredential;
    private String requestScopeKey;
}
