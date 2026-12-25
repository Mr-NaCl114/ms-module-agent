package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunState;
import lombok.*;

/**
 * 推进运行状态并追加过程事件的应用层命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRunProgressCommand {
    private String runId;
    private RunState expectedState;
    private RunState targetState;
    private AppendRunEventCommand event;
}
