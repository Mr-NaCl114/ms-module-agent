package com.lods.agent.domain.service.session;

import com.lods.agent.domain.model.session.MessageSyncQuery;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.model.session.MessageSync;
import com.lods.agent.infrastructure.model.session.MessageSyncCursorQuery;
import com.lods.agent.infrastructure.repo.AgentMessageSyncRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 会话展示消息增量读取领域服务。
 * 核心跳转：会话应用服务 -> {@link AgentMessageSyncRepository}。
 */
@Service
@RequiredArgsConstructor
public class AgentMessageSyncDomainService {

    private final AgentMessageSyncRepository repository;
    private final AgentPersistenceAssembler assembler;

    public List<MessageSync> findAfter(MessageSyncQuery query) {
        return assembler.toMessages(repository.findAfter(
                new MessageSyncCursorQuery(
                        query.getSessionId(), query.getAfterSeq())));
    }

    public long currentCursor(String sessionId) {
        return repository.maxSeq(sessionId);
    }
}
