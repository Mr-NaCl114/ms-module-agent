package com.lods.agent.application.model.run;

import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.core.model.model.ModelFinishReason;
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
public class AgentExecutionOutcomeResult {
    private AgentExecutionKind kind;
    private String finalText;
    private ModelFinishReason finishReason;
    private String pausedSessionEventId;
    private List<String> awaitingToolCallKeys;
    private ModelUsageResult usage;
    private String errorCode;
}
