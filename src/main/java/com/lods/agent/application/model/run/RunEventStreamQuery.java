package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 打开一次带归属校验的事件流查询。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventStreamQuery {
    private String runId;
    private Long afterSeq;
    private Long ownerUserId;
}
