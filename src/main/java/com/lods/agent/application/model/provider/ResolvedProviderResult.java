package com.lods.agent.application.model.provider;

import com.lods.agent.domain.model.provider.ProviderScope;
import com.lods.agent.domain.model.provider.ReasoningEffort;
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
public class ResolvedProviderResult {
    private Long id;
    private ProviderScope scope;
    private Long ownerUserId;
    private String model;
    private String baseUrl;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    private ReasoningEffort reasoningEffort;
    private String apiKeyCiphertext;
    private Integer version;
}
