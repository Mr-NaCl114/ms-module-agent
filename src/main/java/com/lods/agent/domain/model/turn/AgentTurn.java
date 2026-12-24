package com.lods.agent.domain.model.turn;

import com.lods.agent.model.turn.TurnStatus;
import lombok.*;

import java.time.Instant;

/**
 * 用户输入到最终回答的完整逻辑轮次。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentTurn {
    private String id;
    private String sessionId;
    private String idempotencyKey;
    private String requestHash;
    private String content;
    private TurnStatus status;
    private String runId;
    private String responseText;
    private String errorCode;
    private Instant createdAt;
    private Instant finishedAt;
    private Integer version;
}
