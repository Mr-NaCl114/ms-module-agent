package com.lods.agent.core.model.engine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentExecutionRequest {
    private final String sessionId;
    private final String runId;
    private final String agentCode;
    private final String agentName;
    private final String roleDescription;
    private final String systemPrompt;
    private final String toolPrompt;
    private final String userInput;
    private final String modelName;
    private final int contextWindow;
    private final int maxOutputTokens;
    private final int maxModelCalls;
    private final int maxToolCalls;
    private final int maxToolResultChars;
    private final double contextTriggerRatio;
    private final double contextRetainRatio;
    private final List<String> availableToolNames;
}
