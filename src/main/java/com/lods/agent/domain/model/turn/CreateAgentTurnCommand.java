package com.lods.agent.domain.model.turn;

import lombok.*;

/**
 * 创建轮次的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class CreateAgentTurnCommand {
    private String sessionId;
    private String content;
}
