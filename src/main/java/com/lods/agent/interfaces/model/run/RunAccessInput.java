package com.lods.agent.interfaces.model.run;

import lombok.*;

/**
 * 运行查询与事件流的身份输入。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunAccessInput {
    private Long userId;
    private String runId;
    private Long afterSeq;
}
