package com.lods.agent.core.model.tool;

import com.lods.agent.core.model.engine.AgentExecutionRequest;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 一次工具批次的执行命令。
 * 核心跳转：工具决策解析 -> 工具执行 Port。
 */
@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentToolExecutionCommand {
    private final AgentExecutionRequest request;
    private final String responseHandle;
    private final List<ToolDecisionCommand> decisions;
    private final int maxResultChars;
}
