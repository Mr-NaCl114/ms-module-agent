package com.lods.agent.infrastructure.model.memory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Spring AI 会话事件表查询行。
 * 核心跳转：AgentMemorySessionMapper -> 事件编解码。
 */
@Getter
@Setter
@NoArgsConstructor
public class AgentMemoryEventRow {
    private Long seq;
    private String id;
    private String sessionId;
    private LocalDateTime timestamp;
    private String eventType;
    private String messageType;
    private String messageContent;
    private String payload;
    private Boolean synthetic;
    private String metadata;
}
