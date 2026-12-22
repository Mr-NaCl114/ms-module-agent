package com.lods.agent.interfaces.model.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Session 消息增量响应。
 * 核心跳转：会话消息仓库 -> AI 前端缓存。
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDeltaView {
    private Long fromSeq;
    private Long nextCursor;
    private Boolean resetRequired;
    private List<MessageView> messages;
}
