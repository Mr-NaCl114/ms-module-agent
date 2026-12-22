package com.lods.agent.core.model.tool;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 模型请求的一次工具调用。
 * 核心跳转：模型回复 -> 工具决策执行。
 */
@Getter
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentToolCall {
    private final String key;
    private final String name;
}
