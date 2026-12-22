package com.lods.agent.core.context;

import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.agent.core.error.AgentCoreException;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 会话压缩触发与保留预算。
 * 核心跳转：Agent 循环 -> Spring AI 会话压缩适配器。
 */
public final class SessionCompactionPolicy {

    public CompactionBudget resolve(AgentExecutionRequest request) {
        int trigger = Math.max(512, (int) Math.floor(request.contextWindow() * request.contextTriggerRatio()));
        int retain = Math.max(256, (int) Math.floor(request.contextWindow() * request.contextRetainRatio()));
        if (retain >= trigger) {
            throw new AgentCoreException(AgentCoreErrorCode.CONTEXT_RETAIN_INVALID);
        }
        return new CompactionBudget(trigger, retain);
    }

    @Getter
    @AllArgsConstructor
    @Accessors(fluent = true)
    public static class CompactionBudget {
        private final int triggerTokens;
        private final int retainTokens;
    }
}
