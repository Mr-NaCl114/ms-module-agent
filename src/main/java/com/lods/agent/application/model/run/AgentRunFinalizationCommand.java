package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import com.lods.agent.model.turn.TurnStatus;
import lombok.*;

import java.time.Instant;

/**
 * 原子收口运行、轮次、会话槽位和终态事件的应用层命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRunFinalizationCommand {
    private String runId;
    private String turnId;
    private String sessionId;
    private RunState expectedState;
    private RunState targetState;
    private String finalText;
    private String errorCode;
    private String errorMessage;
    private ModelUsageResult usage;
    private Instant occurredAt;
    private TurnStatus turnStatus;
    private RunEventType eventType;
    private String transitionErrorMessage;
}
