package com.lods.agent.model.run;

/**
 * 对外可重放的 Agent 运行事件类型。
 */
public enum RunEventType {
    RUN_ACCEPTED,
    RUN_STARTED,
    MODEL_CALL_STARTED,
    MODEL_TEXT_DELTA,
    TOOL_STARTED,
    TOOL_COMPLETED,
    MODEL_COMPLETED,
    MODEL_FAILED,
    RUN_COMPLETED,
    RUN_FAILED;

    public boolean isTerminal() {
        return this == RUN_COMPLETED || this == RUN_FAILED;
    }
}
