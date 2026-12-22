package com.lods.agent.domain.model.run;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * 工具活动展示状态。
 * 核心跳转：Run Event 快照 -> 前端工具活动。
 */
public enum ToolActivityStatus {
    RUNNING("running"),
    WAITING("waiting"),
    COMPLETED("completed"),
    FAILED("failed");

    private final String code;

    ToolActivityStatus(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }

    @JsonCreator
    public static ToolActivityStatus fromCode(String value) {
        return Arrays.stream(values())
                .filter(item -> item.code.equalsIgnoreCase(value))
                .findFirst()
                .orElse(RUNNING);
    }
}
