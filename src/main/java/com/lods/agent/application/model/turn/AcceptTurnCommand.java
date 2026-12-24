package com.lods.agent.application.model.turn;

import lombok.*;

/**
 * 接纳用户轮次的应用命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AcceptTurnCommand {
    private Long ownerUserId;
    private String sessionId;
    private String idempotencyKey;
    private String content;
}
