package com.lods.agent.application.model.run;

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
public class AgentRunSnapshot {
    private Long agentDefinitionId;
    private String agentCode;
    private String agentName;
    private String roleDescription;
    private String systemPrompt;
    private String toolPrompt;
    private Integer agentVersion;
    private Long providerId;
    private ProviderScope providerScope;
    private Integer providerVersion;
    private String baseUrl;
    private String model;
    private Integer contextWindow;
    private Integer maxOutputTokens;
    private ReasoningEffort reasoningEffort;
    private Integer maxModelCalls;
    private Integer maxToolCalls;
    private Integer maxToolResultChars;
    private Double contextTriggerRatio;
    private Double contextRetainRatio;
}
