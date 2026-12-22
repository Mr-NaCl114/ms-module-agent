package com.lods.agent.core.model.model;

/**
 * 与供应商无关的模型结束原因。
 * 核心跳转：Spring AI FinishReason 适配 -> 业务结局判定。
 */
public enum ModelFinishReason {
    STOP,
    LENGTH,
    CONTENT_FILTER,
    TOOL_CALLS,
    UNKNOWN
}
