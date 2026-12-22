package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.session.MessageSyncCursorQuery;

import com.lods.agent.infrastructure.repo.mapper.MessageSyncMapper;
import com.lods.agent.infrastructure.model.session.MessageSyncRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 会话展示消息读取仓储。
 * 核心跳转：会话领域服务 -> MessageSyncMapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentMessageSyncRepository {

    private final MessageSyncMapper mapper;

    public List<MessageSyncRow> findAfter(MessageSyncCursorQuery query) {
        return mapper.selectDisplayMessages(query.getSessionId(), query.getAfterSeq());
    }

    public long maxSeq(String sessionId) {
        return mapper.selectMaxSeq(sessionId);
    }
}
