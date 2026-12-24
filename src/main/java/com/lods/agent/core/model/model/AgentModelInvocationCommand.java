package com.lods.agent.core.model.model;

import com.lods.agent.core.port.AgentEventSink;
import lombok.*;

/**
 * 通过模型端口调用一次逻辑模型交换的输入。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentModelInvocationCommand {
    private String sessionId;
    private String runId;
    private String userInput;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean demoToolEnabled;
    private AgentEventSink eventSink;
}
