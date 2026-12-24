package com.lods.agent.core.model.model;

import lombok.*;

/**
 * 单次逻辑模型交换的 token 用量。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentModelUsage {
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
}
