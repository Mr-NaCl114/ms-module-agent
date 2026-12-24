package com.lods.agent.application.model.run;

import lombok.*;

/**
 * 订阅运行实时事件的应用命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventSubscriptionCommand {
    private String runId;
    private Long afterSeq;
}
