package com.lods.agent.domain.model.run;

import com.lods.agent.model.run.RunState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 带前置状态校验的运行迁移领域命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRunTransitionCommand {
    private String runId;
    private RunState expectedState;
    private RunState targetState;
    private String errorCode;
    private String errorMessage;
    private Instant occurredAt;
}
