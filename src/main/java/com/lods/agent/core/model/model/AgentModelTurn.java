package com.lods.agent.core.model.model;

import com.lods.agent.core.model.tool.AgentToolCall;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 核心循环可消费的一次模型回合。
 * 核心跳转：模型适配器 -> Agent 循环。
 */
@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentModelTurn {
    private final String responseHandle;
    private final String text;
    private final ModelFinishReason finishReason;
    private final List<AgentToolCall> toolCalls;
    private final List<String> awaitingDecisionKeys;
    private final ModelUsage usage;
}
