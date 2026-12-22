package com.lods.agent.core.model.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class ModelUsage {
    private final Integer promptTokens;
    private final Integer completionTokens;
    private final Integer totalTokens;
    private final String nativeUsageJson;

    public static ModelUsage empty() {
        return builder().build();
    }
}
