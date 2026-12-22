package com.lods.agent.application.model.run;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentExecutionContext {
    private String sessionId;
    private String runId;
    private String agentCode;
    private String agentName;
    private String roleDescription;
    private String systemPrompt;
    private String toolPrompt;
    private String userInput;
    private String modelName;
    private int contextWindow;
    private int maxOutputTokens;
    private int maxModelCalls;
    private int maxToolCalls;
    private int maxToolResultChars;
    private double contextTriggerRatio;
    private double contextRetainRatio;
    private List<String> availableToolNames;
}
