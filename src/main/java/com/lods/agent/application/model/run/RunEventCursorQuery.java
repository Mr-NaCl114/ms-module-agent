package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 回放运行事件的应用查询。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventCursorQuery {
    private String runId;
    private Long afterSeq;
}
