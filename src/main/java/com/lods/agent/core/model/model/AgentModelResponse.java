package com.lods.agent.core.model.model;

import lombok.*;

/**
 * 模型端口返回的供应商无关结果。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentModelResponse {
    private String text;
    private AgentModelFinishReason finishReason;
    private AgentModelUsage usage;
    private String detail;
}
