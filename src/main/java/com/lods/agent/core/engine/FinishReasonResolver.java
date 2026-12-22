package com.lods.agent.core.engine;

import com.lods.agent.core.error.AgentCoreErrorCode;
import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.model.AgentModelTurn;

/**
 * 将模型结束原因转换为业务结局。
 * 核心跳转：模型回合 -> AgentExecutionOutcome。
 */
public final class FinishReasonResolver {

    public AgentExecutionOutcome resolve(AgentModelTurn turn) {
        return switch (turn.finishReason()) {
            case STOP -> AgentExecutionOutcome.completed(
                    turn.text() == null ? "" : turn.text(), turn.finishReason(), turn.usage());
            case LENGTH -> AgentExecutionOutcome.failed(
                    AgentExecutionKind.FAILED, AgentCoreErrorCode.MODEL_LENGTH_LIMIT, turn.usage());
            case CONTENT_FILTER -> AgentExecutionOutcome.failed(
                    AgentExecutionKind.FAILED, AgentCoreErrorCode.MODEL_CONTENT_FILTERED, turn.usage());
            case TOOL_CALLS -> AgentExecutionOutcome.failed(
                    AgentExecutionKind.FAILED, AgentCoreErrorCode.UNRESOLVED_TOOL_CALL, turn.usage());
            case UNKNOWN -> {
                // TODO 关注供应商 FinishReason 协议变化，及时补充明确映射。
                yield AgentExecutionOutcome.failed(
                        AgentExecutionKind.FAILED,
                        AgentCoreErrorCode.MODEL_UNKNOWN_FINISH_REASON,
                        turn.usage());
            }
        };
    }
}
