package com.lods.agent.core.engine;

import com.lods.agent.core.context.ContextBudget;
import com.lods.agent.core.context.SessionCompactionPolicy;
import com.lods.agent.core.context.TokenCounterPort;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.prompt.SystemPromptAssembler;

/**
 * 默认 Agent 核心模板实例。
 * 核心跳转：{@link AbstractAgentKernel} -> Spring AI 模型适配器。
 */
public final class AgentKernel extends AbstractAgentKernel<AgentModelTurn, AgentToolExecutionResult> {

    public AgentKernel(TokenCounterPort tokenCounter) {
        super(
                new SystemPromptAssembler(),
                new ContextBudget(tokenCounter),
                new SessionCompactionPolicy(),
                new FinishReasonResolver(),
                new ToolDecisionResolver());
    }
}
