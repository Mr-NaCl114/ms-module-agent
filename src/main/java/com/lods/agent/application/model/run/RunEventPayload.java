package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 可序列化的运行事件数据载荷。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventPayload {
    private String delta;
    private String toolName;
    private String toolCallId;
    private String finalText;
    private String errorCode;
    private String errorMessage;
    private ModelUsageResult usage;
}
