package com.lods.agent.interfaces.model.turn;

import lombok.*;

/**
 * 轮次已接纳的 HTTP 响应。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class TurnAcceptedView {
    private String sessionId;
    private String turnId;
    private String runId;
    private String status;
    private String eventsUrl;
}
