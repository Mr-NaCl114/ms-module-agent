package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 应用层模型 token 用量值对象。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class ModelUsageResult {
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
}
