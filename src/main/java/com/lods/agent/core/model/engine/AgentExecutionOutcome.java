package com.lods.agent.core.model.engine;

import com.lods.agent.core.model.model.AgentModelUsage;
import lombok.*;

/**
 * 内核执行片段完成后返回给应用层的结构化结局。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentExecutionOutcome {
    private AgentExecutionStatus status;
    private String finalText;
    private String errorCode;
    private String errorMessage;
    private AgentModelUsage usage;
}
