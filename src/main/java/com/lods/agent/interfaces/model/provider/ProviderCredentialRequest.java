package com.lods.agent.interfaces.model.provider;

import com.lods.agent.domain.model.provider.ProviderKeyAlgorithm;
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
public class ProviderCredentialRequest {
    private String keyId;
    private ProviderKeyAlgorithm algorithm;
    private String ciphertext;
    private String requestId;
    private String issuedAt;
}
