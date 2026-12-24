package com.lods.agent.domain.model.run;

import lombok.*;

/**
 * 运行事件回放游标查询。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentRunEventCursorQuery {
    private String runId;
    private Long afterSeq;
}
