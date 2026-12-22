package com.lods.agent.infrastructure.model.memory;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Spring AI 会话事件写入参数。
 * 核心跳转：会话仓储 -> AgentMemorySessionMapper。
 */
@Getter
@AllArgsConstructor
public class AgentMemoryEventInsert {
    private final String id;
    private final String sessionId;
    private final LocalDateTime timestamp;
    private final String eventType;
    private final String messageType;
    private final String messageContent;
    private final String payload;
    private final Boolean synthetic;
    private final String metadata;
}
