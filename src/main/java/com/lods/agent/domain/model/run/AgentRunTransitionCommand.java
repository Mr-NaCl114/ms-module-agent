package com.lods.agent.domain.model.run;

import com.lods.agent.model.run.RunState;
import lombok.*;

/**
 * 带前置状态校验的运行迁移领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentRunTransitionCommand {
    private String runId;
    private RunState expectedState;
    private RunState targetState;
    private String errorCode;
    private String errorMessage;
}
