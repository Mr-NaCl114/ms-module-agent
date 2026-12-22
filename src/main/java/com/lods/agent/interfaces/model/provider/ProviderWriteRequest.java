package com.lods.agent.interfaces.model.provider;

import com.lods.agent.domain.model.provider.ReasoningEffort;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ProviderWriteRequest {
    @NotBlank @Size(max = 128)
    private String name;
    @NotBlank @Size(max = 512)
    private String baseUrl;
    @NotBlank @Size(max = 191)
    private String model;
    @NotNull @Min(4096) @Max(2_000_000)
    private Integer contextWindow;
    @NotNull @Min(256) @Max(131_072)
    private Integer maxOutputTokens;
    private ReasoningEffort reasoningEffort;
    @NotNull
    private Boolean enabled;
    private ProviderCredentialRequest providerKeyEnvelope;
}
