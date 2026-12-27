package com.lods.agent.core.model.event;

import com.lods.agent.core.model.model.AgentModelUsage;
import lombok.*;

import java.time.Instant;

/**
 * 内核向应用层输出的结构化过程事件。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentCoreEvent {
    private String sessionId;
    private String runId;
    private AgentCoreEventType type;
    private Instant occurredAt;
    private String toolName;
    private String toolCallId;
    private String toolResult;
    private String delta;
    private String finalText;
    private String errorCode;
    private String errorMessage;
    private AgentModelUsage usage;
}
