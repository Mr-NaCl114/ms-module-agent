package com.lods.agent.domain.model.session;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 会话展示消息的领域读取结果。
 * 核心跳转：展示消息仓储 -> 会话快照应用服务。
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageSync {
    private Long seq;
    private String eventId;
    private String messageType;
    private String content;
    private Boolean synthetic;
    private LocalDateTime occurredAt;
}
