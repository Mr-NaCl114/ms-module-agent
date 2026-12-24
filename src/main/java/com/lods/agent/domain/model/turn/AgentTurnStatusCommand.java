package com.lods.agent.domain.model.turn;

import com.lods.agent.model.turn.TurnStatus;
import lombok.*;

/**
 * 推进轮次状态的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentTurnStatusCommand {
    private String turnId;
    private TurnStatus status;
    private String responseText;
    private String errorCode;
}
