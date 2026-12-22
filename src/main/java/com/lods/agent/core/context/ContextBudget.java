package com.lods.agent.core.context;

import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.agent.core.error.AgentCoreException;
import com.lods.agent.core.model.context.ContextBudgetValidationCommand;

/**
 * 模型调用前的硬输入预算计算。
 * 核心跳转：Agent 循环 -> 模型调用。
 */
public final class ContextBudget {

    private final TokenCounterPort tokenCounter;

    public ContextBudget(TokenCounterPort tokenCounter) {
        this.tokenCounter = tokenCounter;
    }

    public void validate(ContextBudgetValidationCommand command) {
        var request = command.getRequest();
        int hardInput = request.contextWindow() - request.maxOutputTokens()
                - Math.max(512, request.contextWindow() / 10);
        if (hardInput <= 0) {
            throw new AgentCoreException(AgentCoreErrorCode.INPUT_BUDGET_INVALID);
        }
        int estimated = command.getHistoryTokenEstimate()
                + tokenCounter.count(command.getSystemPrompt())
                + tokenCounter.count(command.getUserInput() == null ? "" : command.getUserInput())
                + request.availableToolNames().stream().mapToInt(tokenCounter::count).sum();
        if (estimated > hardInput) {
            throw new AgentCoreException(AgentCoreErrorCode.CONTEXT_OVERFLOW);
        }
    }
}
