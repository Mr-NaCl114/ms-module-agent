package com.lods.agent.domain.model.session;

/**
 * 会话展示消息角色。
 * 核心跳转：会话记忆查询 -> MessageView -> 前端消息列表。
 */
public enum MessageRole {
    USER,
    ASSISTANT,
    TOOL,
    SYSTEM
}
