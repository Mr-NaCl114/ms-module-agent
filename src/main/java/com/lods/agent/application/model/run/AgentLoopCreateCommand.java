package com.lods.agent.application.model.run;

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
public class AgentLoopCreateCommand {
    private String baseUrl;
    private String apiKey;
    private String model;
    private int maxOutputTokens;
    private ReasoningEffort reasoningEffort;
}
