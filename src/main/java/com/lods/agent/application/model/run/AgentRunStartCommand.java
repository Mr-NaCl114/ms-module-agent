package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import com.lods.agent.model.turn.TurnStatus;
import lombok.*;

import java.time.Instant;

/**
 * 启动已领取运行的应用层命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRunStartCommand {
    private String runId;
    private String turnId;
    private Instant occurredAt;
    private RunState expectedRunState;
    private RunState targetRunState;
    private TurnStatus targetTurnStatus;
    private RunEventType eventType;
    private RunEventPayload eventPayload;
}
