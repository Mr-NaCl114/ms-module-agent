package com.lods.agent.infrastructure.model.memory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Spring AI 会话主表查询行。
 * 核心跳转：AgentMemorySessionMapper -> 会话仓储。
 */
@Getter
@Setter
@NoArgsConstructor
public class AgentMemorySessionRow {
    private String id;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String metadata;
    private Long eventVersion;
}
