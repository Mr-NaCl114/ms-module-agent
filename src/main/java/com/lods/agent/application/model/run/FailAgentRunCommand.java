package com.lods.agent.application.model.run;

import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.domain.exception.AgentErrorCode;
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
public class FailAgentRunCommand {
    private String runId;
    private AgentExecutionKind kind;
    private AgentErrorCode errorCode;
    private int modelCalls;
    private int toolCalls;
}
