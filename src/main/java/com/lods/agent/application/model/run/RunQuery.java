package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 查询运行状态的应用查询。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunQuery {
    private String runId;
    private Long ownerUserId;
}
