package com.lods.agent.core.model.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * Agent 运行事件的稳定 wire 类型。
 * 核心跳转：Agent 循环 -> 运行事件持久化/SSE。
 */
public enum AgentEventType {
    KERNEL_STARTED("kernel.started"),
    KERNEL_RESUMED("kernel.resumed"),
    CONFIG_FROZEN("config.frozen"),
    RUN_STARTED("run.started"),
    MODEL_ITERATION("model.iteration"),
    MODEL_STARTED("model.started"),
    MODEL_RESUMED("model.resumed"),
    MODEL_DELTA("model.delta"),
    MESSAGE_DELTA("message.delta"),
    TOOL_REQUESTED("tool.requested"),
    TOOL_COMPLETED("tool.completed"),
    RUN_WAITING_USER("run.waiting_user"),
    APPROVAL_REQUIRED("approval.required"),
    APPROVAL_RESOLVED("approval.resolved"),
    RUN_RESUMED("run.resumed"),
    RUN_COMPLETED("run.completed"),
    RUN_FAILED("run.failed"),
    RUN_CANCELLED("run.cancelled"),
    RUN_INTERRUPTED("run.interrupted"),
    RUN_ERROR("run.error"),
    RUN_SUCCEEDED("run.succeeded"),
    RUN_CANCELED("run.canceled"),
    TURN_COMPLETED("turn.completed"),
    TURN_FAILED("turn.failed"),
    STREAM_RESET("stream.reset"),
    HEARTBEAT("heartbeat"),
    UNKNOWN("unknown");

    private final String code;

    AgentEventType(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }

    @JsonCreator
    public static AgentEventType fromCode(String code) {
        return Arrays.stream(values())
                .filter(value -> value.code.equals(code))
                .findFirst()
                .orElse(UNKNOWN);
    }
}
