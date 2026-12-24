package com.lods.agent.domain.model.turn;

import lombok.*;

/**
 * 按会话与幂等键查询轮次。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentTurnIdempotencyQuery {
    private String sessionId;
    private String idempotencyKey;
}
