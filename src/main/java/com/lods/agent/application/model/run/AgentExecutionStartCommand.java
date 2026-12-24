package com.lods.agent.application.model.run;

import com.lods.agent.core.port.AgentEventSink;
import lombok.*;

/**
 * 启动一次内核执行片段的编排命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentExecutionStartCommand {
    private String sessionId;
    private String runId;
    private String turnId;
    private String userInput;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean demoToolEnabled;
    private AgentEventSink eventSink;
}
