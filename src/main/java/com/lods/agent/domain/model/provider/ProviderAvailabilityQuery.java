package com.lods.agent.domain.model.provider;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProviderAvailabilityQuery {
    private Long providerId;
    private Long userId;
}
