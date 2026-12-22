package com.lods.agent.domain.model.provider;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;

import java.util.Arrays;

/**
 * 模型推理强度档位。
 * 核心跳转：Provider 配置 -> Spring AI Responses 请求。
 */
public enum ReasoningEffort {
    NONE("none"),
    MINIMAL("minimal"),
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high"),
    XHIGH("xhigh"),
    MAX("max"),
    ULTRA("ultra");

    private final String code;

    ReasoningEffort(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }

    @JsonCreator
    public static ReasoningEffort fromCode(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Arrays.stream(values())
                .filter(item -> item.code.equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new AgentException(AgentErrorCode.PARAMETER_INVALID));
    }
}
