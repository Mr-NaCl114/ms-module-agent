package com.lods.agent.application.model.run;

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
public class ModelUsageResult {
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
    private String nativeUsageJson;
}
