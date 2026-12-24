package com.lods.agent.domain.model.turn;

import lombok.*;

/**
 * 为已创建的轮次绑定运行标识。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AssignAgentTurnRunCommand {
    private String turnId;
    private String runId;
}
