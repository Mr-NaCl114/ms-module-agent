package com.lods.agent.interfaces.model.turn;

import lombok.*;

/**
 * 控制器提取身份后的轮次输入。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class TurnCreateInput {
    private Long userId;
    private String sessionId;
    private String content;
}
