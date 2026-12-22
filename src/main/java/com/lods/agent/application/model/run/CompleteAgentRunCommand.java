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
public class CompleteAgentRunCommand {
    private String runId;
    private AgentExecutionOutcomeResult outcome;
    private int modelCalls;
    private int toolCalls;
}
