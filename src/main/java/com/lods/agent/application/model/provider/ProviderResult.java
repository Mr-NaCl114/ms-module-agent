package com.lods.agent.application.model.provider;

import com.lods.agent.domain.model.provider.ProviderScope;
import com.lods.agent.domain.model.provider.ReasoningEffort;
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
public class ProviderResult {
    private Long id;
    private ProviderScope scope;
    private Long ownerUserId;
    private String name;
    private String baseUrl;
    private String model;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    private ReasoningEffort reasoningEffort;
    private Boolean enabled;
    private Boolean isDefault;
    private Boolean apiKeyConfigured;
    private String apiKeyHint;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
