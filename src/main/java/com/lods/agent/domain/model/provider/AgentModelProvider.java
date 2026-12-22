package com.lods.agent.domain.model.provider;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentModelProvider {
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
    private String defaultKey;
    private String apiKeyCiphertext;
    private String apiKeyHint;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean isDefault() {
        return "DEFAULT".equals(defaultKey);
    }

    public boolean isApiKeyConfigured() {
        return apiKeyCiphertext != null && !apiKeyCiphertext.isBlank();
    }
}
