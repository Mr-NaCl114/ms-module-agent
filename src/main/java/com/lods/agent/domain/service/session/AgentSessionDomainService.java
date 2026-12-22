package com.lods.agent.domain.service.session;

import com.lods.agent.domain.model.session.AssignActiveRunCommand;
import com.lods.agent.domain.model.session.CloseAgentSessionCommand;
import com.lods.agent.domain.model.session.CreateAgentSessionCommand;
import com.lods.agent.domain.model.session.OwnedSessionQuery;
import com.lods.agent.domain.model.session.ReleaseActiveRunCommand;
import com.lods.agent.domain.model.session.RequireOwnedSessionQuery;
import com.lods.agent.domain.model.session.SaveAgentSessionCommand;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.SessionState;
import com.lods.agent.infrastructure.model.session.OwnedSessionLookupQuery;
import com.lods.agent.infrastructure.model.session.PersistAgentSessionCommand;
import com.lods.agent.infrastructure.repo.AgentSessionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;

/**
 * 会话记录持久化、锁定和过期处理。
 * 核心跳转：会话应用服务 -> {@link AgentSessionDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class AgentSessionDomainService {
    private final AgentSessionRecordRepository repository;
    private final AgentPersistenceAssembler assembler;

    public AgentSession create(CreateAgentSessionCommand command) {
        AgentSession session = new AgentSession();
        session.setId(command.getId());
        session.setOwnerUserId(command.getOwnerUserId());
        session.setProviderId(command.getProviderId());
        session.setAgentDefinitionId(command.getAgentDefinitionId());
        session.setTitle(command.getTitle() == null || command.getTitle().isBlank()
                ? "新对话" : command.getTitle().trim());
        session.setStatus(SessionState.ACTIVE.name());
        session.setLastActivityAt(command.getNow());
        session.setExpiresAt(command.getNow().plus(command.getTimeToLive()));
        session.setVersion(0);
        session.setCreatedAt(command.getNow());
        session.setUpdatedAt(command.getNow());
        repository.save(new PersistAgentSessionCommand(
                assembler.toRow(session)));
        return session;
    }

    public AgentSession findById(String id) {
        return assembler.toModel(repository.findById(id));
    }

    public AgentSession findForUpdate(String id) {
        return assembler.toModel(repository.findForUpdate(id));
    }

    public AgentSession requireOwned(RequireOwnedSessionQuery query) {
        AgentSession session = findById(query.getSessionId());
        if (session == null || !query.getUserId().equals(session.getOwnerUserId())) {
            throw new AgentException(AgentErrorCode.SESSION_NOT_FOUND);
        }
        if (SessionState.EXPIRED.name().equals(session.getStatus())
                || session.getExpiresAt().isBefore(query.getNow())) {
            throw new AgentException(AgentErrorCode.SESSION_EXPIRED);
        }
        if (SessionState.CLOSED.name().equals(session.getStatus())) {
            throw new AgentException(AgentErrorCode.SESSION_CLOSED);
        }
        return session;
    }

    public void close(CloseAgentSessionCommand command) {
        AgentSession session = findForUpdate(command.getSessionId());
        if (session == null || !command.getUserId().equals(session.getOwnerUserId())) {
            throw new AgentException(AgentErrorCode.SESSION_NOT_FOUND);
        }
        if (session.getActiveRunId() != null) {
            throw new AgentException(AgentErrorCode.RUN_IN_PROGRESS);
        }
        session.setStatus(SessionState.CLOSED.name());
        session.setUpdatedAt(command.getNow());
        session.setLastActivityAt(command.getNow());
        session.setVersion(session.getVersion() + 1);
        repository.save(new PersistAgentSessionCommand(
                assembler.toRow(session)));
    }

    public void assignActiveRun(AssignActiveRunCommand command) {
        AgentSession session = findForUpdate(command.getSessionId());
        if (session == null) {
            throw new AgentException(AgentErrorCode.SESSION_NOT_FOUND);
        }
        session.setActiveRunId(command.getRunId());
        session.setLastActivityAt(command.getNow());
        session.setUpdatedAt(command.getNow());
        session.setVersion(session.getVersion() + 1);
        repository.save(new PersistAgentSessionCommand(
                assembler.toRow(session)));
    }

    public void releaseActiveRun(ReleaseActiveRunCommand command) {
        AgentSession session = findForUpdate(command.getSessionId());
        if (session == null) {
            return;
        }
        session.setActiveRunId(null);
        session.setLastActivityAt(command.getNow());
        session.setUpdatedAt(command.getNow());
        session.setVersion(session.getVersion() + 1);
        repository.save(new PersistAgentSessionCommand(
                assembler.toRow(session)));
    }

    public List<AgentSession> listOwned(OwnedSessionQuery query) {
        return repository.listOwned(new OwnedSessionLookupQuery(
                        query.getUserId(), query.getLimit()))
                .stream().map(assembler::toModel).toList();
    }

    public void save(SaveAgentSessionCommand command) {
        repository.save(new PersistAgentSessionCommand(
                assembler.toRow(command.getSession())));
    }

    public int expireActiveSessions(java.time.LocalDateTime now) {
        return repository.expireActiveSessions(now);
    }
}
