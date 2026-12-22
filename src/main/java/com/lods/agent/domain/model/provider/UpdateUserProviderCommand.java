package com.lods.agent.domain.model.provider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserProviderCommand {
    private Long userId;
    private Long providerId;
    private ProviderConfiguration configuration;
    private LocalDateTime now;
}
