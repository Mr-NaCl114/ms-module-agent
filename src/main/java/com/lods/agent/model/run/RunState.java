package com.lods.agent.model.run;

/**
 * 一次 Agent 运行的状态。
 */
public enum RunState {
    ACCEPTED,
    PREPARING,
    RUNNING_MODEL,
    RUNNING_TOOLS,
    COMPLETED,
    FAILED,
    CANCELLED,
    INTERRUPTED;

    public boolean isTerminal() {
        return this == COMPLETED
                || this == FAILED
                || this == CANCELLED
                || this == INTERRUPTED;
    }
}
