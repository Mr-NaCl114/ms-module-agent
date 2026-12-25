package com.lods.agent.application.model.turn;

import com.lods.agent.model.turn.TurnStatus;
import lombok.*;

/**
 * 轮次接纳结果，返回运行标识和事件流地址。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class TurnAcceptedResult {
    private String sessionId;
    private String turnId;
    private String runId;
    private TurnStatus status;
    private String eventsUrl;
    private boolean dispatchRequired;
}
