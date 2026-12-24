package com.lods.agent.domain.model.turn;

import lombok.*;

/**
 * 创建幂等轮次的领域命令。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class CreateAgentTurnCommand {
    private String sessionId;
    private String idempotencyKey;
    private String requestHash;
    private String content;
}
