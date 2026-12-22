package com.lods.agent.interfaces.model.approval;

import com.lods.agent.interfaces.model.provider.ProviderCredentialRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecisionRequest {
    @NotNull
    private Integer approvalVersion;
    @NotEmpty
    private List<@Valid DecisionItemRequest> decisions;
    private ProviderCredentialRequest providerKeyEnvelope;
}
