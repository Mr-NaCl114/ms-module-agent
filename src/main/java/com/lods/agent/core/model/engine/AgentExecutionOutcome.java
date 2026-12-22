package com.lods.agent.core.model.engine;

import com.lods.agent.core.model.model.ModelFinishReason;
import com.lods.agent.core.model.model.ModelUsage;

import com.lods.agent.core.error.AgentCoreErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentExecutionOutcome {
    private final AgentExecutionKind kind;
    private final String finalText;
    private final ModelFinishReason finishReason;
    private final String pausedSessionEventId;
    private final List<String> awaitingToolCallKeys;
    private final ModelUsage usage;
    private final AgentCoreErrorCode errorCode;

    public static AgentExecutionOutcome completed(String text, ModelFinishReason finishReason, ModelUsage usage) {
        return builder()
                .kind(AgentExecutionKind.COMPLETED)
                .finalText(text)
                .finishReason(finishReason)
                .awaitingToolCallKeys(List.of())
                .usage(usage)
                .build();
    }

    public static AgentExecutionOutcome waiting(
            String pausedSessionEventId, List<String> awaitingToolCallKeys, ModelUsage usage) {
        return builder()
                .kind(AgentExecutionKind.WAITING_USER)
                .finalText("")
                .finishReason(ModelFinishReason.TOOL_CALLS)
                .pausedSessionEventId(pausedSessionEventId)
                .awaitingToolCallKeys(awaitingToolCallKeys)
                .usage(usage)
                .build();
    }

    public static AgentExecutionOutcome failed(
            AgentExecutionKind kind, AgentCoreErrorCode errorCode, ModelUsage usage) {
        return builder()
                .kind(kind)
                .finalText("")
                .awaitingToolCallKeys(List.of())
                .usage(usage)
                .errorCode(errorCode)
                .build();
    }
}
