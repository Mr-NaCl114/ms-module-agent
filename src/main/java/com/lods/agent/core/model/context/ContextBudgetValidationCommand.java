package com.lods.agent.core.model.context;

import com.lods.agent.core.model.engine.AgentExecutionRequest;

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
public class ContextBudgetValidationCommand {
    private AgentExecutionRequest request;
    private String systemPrompt;
    private String userInput;
    private int historyTokenEstimate;
}
