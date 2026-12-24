package com.lods.agent.infrastructure.repo;

import com.lods.agent.domain.model.session.ActivateAgentRunCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.AgentSessionQuery;
import com.lods.agent.domain.model.session.ReleaseAgentRunCommand;
import com.lods.agent.domain.port.AgentSessionRepository;
import com.lods.agent.infrastructure.assembler.PersistenceAssembler;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import com.lods.agent.infrastructure.repo.mapper.AgentSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * 会话仓储实现，封装 MyBatis-Plus 行模型与领域对象转换。
 */
@Repository
@RequiredArgsConstructor
public class AgentSessionRepositoryImpl implements AgentSessionRepository {

    private final AgentSessionMapper mapper;
    private final PersistenceAssembler assembler;

    @Override
    public AgentSession insert(AgentSession session) {
        AgentSessionRow row = assembler.toRow(session);
        mapper.insert(row);
        return session;
    }

    @Override
    public Optional<AgentSession> findById(String sessionId) {
        return Optional.ofNullable(mapper.selectById(sessionId))
                .map(assembler::toDomain);
    }

    @Override
    public Optional<AgentSession> findOwnedById(AgentSessionQuery query) {
        return findById(query.getSessionId())
                .filter(session -> session.getOwnerUserId().equals(query.getOwnerUserId()));
    }

    @Override
    public boolean activateRun(ActivateAgentRunCommand command) {
        return mapper.activateRun(
                command.getSessionId(),
                command.getOwnerUserId(),
                command.getRunId(),
                Instant.now()) == 1;
    }

    @Override
    public boolean releaseRun(ReleaseAgentRunCommand command) {
        return mapper.releaseRun(
                command.getSessionId(),
                command.getRunId(),
                Instant.now()) == 1;
    }
}
