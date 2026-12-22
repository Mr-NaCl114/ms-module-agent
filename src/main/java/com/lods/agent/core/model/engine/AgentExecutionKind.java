package com.lods.agent.core.model.engine;

public enum AgentExecutionKind {
    COMPLETED,
    WAITING_USER,
    FAILED,
    CANCELLED,
    LIMIT_EXCEEDED,
    CONTEXT_OVERFLOW,
    INTERRUPTED
}
