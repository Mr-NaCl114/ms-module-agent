package com.lods.agent.core.engine;

import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.agent.core.error.AgentCoreException;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.tool.AgentToolCall;
import com.lods.agent.core.model.tool.ToolDecisionCommand;
import com.lods.agent.core.model.tool.ToolDecisionValidationCommand;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 校验审批决定与模型工具调用的一一绑定。
 * 核心跳转：审批恢复 -> 工具执行 Port。
 */
public final class ToolDecisionResolver {

    public List<ToolDecisionCommand> validate(ToolDecisionValidationCommand command) {
        AgentModelTurn turn = command.getTurn();
        List<ToolDecisionCommand> decisions = command.getDecisions();
        Set<String> expected = turn.toolCalls().stream().map(AgentToolCall::key).collect(java.util.stream.Collectors.toSet());
        Set<String> actual = new HashSet<>();
        for (ToolDecisionCommand decision : decisions) {
            if (!expected.contains(decision.toolCallKey())) {
                throw new AgentCoreException(AgentCoreErrorCode.APPROVAL_TOOL_UNKNOWN);
            }
            if (!actual.add(decision.toolCallKey())) {
                throw new AgentCoreException(AgentCoreErrorCode.APPROVAL_DUPLICATE_DECISION);
            }
        }
        if (!actual.equals(expected)) {
            throw new AgentCoreException(AgentCoreErrorCode.APPROVAL_DECISIONS_INCOMPLETE);
        }
        return List.copyOf(decisions);
    }
}
