package com.lods.agent.core.model.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 工具批次执行后的可回流结果。
 * 核心跳转：工具执行 Port -> 下一轮模型调用。
 */
@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentToolExecutionResult {
    private final String continuationHandle;
    private final ToolExecutionStatus status;
    private final int toolCallCount;
    private final List<String> completedToolKeys;
    private final String summary;
}
