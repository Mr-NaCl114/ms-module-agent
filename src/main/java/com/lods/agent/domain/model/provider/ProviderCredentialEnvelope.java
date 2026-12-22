package com.lods.agent.domain.model.provider;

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
public class ProviderCredentialEnvelope {
    private String keyId;
    private ProviderKeyAlgorithm algorithm;
    private String ciphertext;
    private String requestId;
    private String issuedAt;
}
