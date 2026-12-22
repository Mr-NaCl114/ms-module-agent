package com.lods.agent.interfaces.model.turn;

import com.lods.agent.interfaces.model.provider.ProviderCredentialRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class TurnCreateRequest {
    @NotBlank @Size(max = 200_000)
    private String content;
    private ProviderCredentialRequest providerKeyEnvelope;
}
