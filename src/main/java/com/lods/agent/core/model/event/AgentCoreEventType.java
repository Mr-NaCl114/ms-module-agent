package com.lods.agent.core.model.event;

/**
 * 与模型供应商无关的内核事件类型。
 */
public enum AgentCoreEventType {
    MODEL_CALL_STARTED,
    MODEL_TEXT_DELTA,
    TOOL_STARTED,
    TOOL_COMPLETED,
    MODEL_COMPLETED,
    MODEL_FAILED
}
