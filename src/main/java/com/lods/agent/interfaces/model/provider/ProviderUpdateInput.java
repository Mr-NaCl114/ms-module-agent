package com.lods.agent.interfaces.model.provider;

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
public class ProviderUpdateInput {
    private Long userId;
    private Long providerId;
    private ProviderWriteRequest request;
}
