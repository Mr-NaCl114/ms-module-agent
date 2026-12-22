package com.lods.agent.infrastructure.model.provider;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvailableProviderQuery {
    private Long providerId;
    private Long userId;
}
