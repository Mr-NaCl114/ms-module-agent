package com.lods.agent.domain.model.turn;

import com.lods.agent.model.turn.TurnStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 推进轮次状态的领域命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentTurnStatusCommand {
    private String turnId;
    private TurnStatus status;
    private String responseText;
    private String errorCode;
    private Instant occurredAt;
}
