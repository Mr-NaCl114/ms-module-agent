package com.lods.agent.core.model.engine;

import com.lods.agent.core.port.AgentEventSink;
import lombok.*;

/**
 * 内核执行片段所需的不可变输入。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentExecutionCommand {
    private String sessionId;
    private String runId;
    private String turnId;
    private String userInput;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean demoToolEnabled;
    private AgentEventSink eventSink;
}
