package com.lods.agent.core.model.model;

import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 一次模型调用的纯业务输入。
 * 核心跳转：Agent 循环 -> 模型 Port。
 */
@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentModelCall {
    private final AgentExecutionRequest request;
    private final String systemPrompt;
    private final String userInput;
    private final AgentToolExecutionResult toolResult;
    private final int compactionTriggerTokens;
    private final int compactionRetainTokens;
}
