package com.lods.agent.application.model.run;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 可序列化的运行事件数据载荷。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunEventPayload {
    private String delta;
    private String toolName;
    private String toolCallId;
    private String toolResult;
    private String finalText;
    private String errorCode;
    private String errorMessage;
    private ModelUsageResult usage;
}
