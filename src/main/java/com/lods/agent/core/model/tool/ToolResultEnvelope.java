package com.lods.agent.core.model.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@Accessors(fluent = true)
public class ToolResultEnvelope {
    private final ToolExecutionStatus status;
    private final String code;
    private final String summary;
    private final Object data;
    private final List<String> warnings;
    private final boolean truncated;
    private final String continuation;
    private final boolean retryable;

    public static ToolResultEnvelope success(String code, String summary, Object data, List<String> warnings,
                                             boolean truncated, String continuation) {
        return builder()
                .status(ToolExecutionStatus.SUCCESS)
                .code(code)
                .summary(summary)
                .data(data)
                .warnings(warnings)
                .truncated(truncated)
                .continuation(continuation)
                .retryable(false)
                .build();
    }

    public static ToolResultEnvelope error(String code, String category, String message, boolean retryable) {
        return builder()
                .status(ToolExecutionStatus.ERROR)
                .code(code)
                .summary(category + ": " + message)
                .warnings(List.of())
                .retryable(retryable)
                .build();
    }
}
