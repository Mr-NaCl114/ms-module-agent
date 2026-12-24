package com.lods.agent.domain.service.session;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.session.*;
import com.lods.agent.domain.port.AgentSessionRepository;
import com.lods.agent.model.session.SessionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * 会话原子领域规则，负责创建、归属校验和唯一活动运行槽。
 */
@Service
@RequiredArgsConstructor
public class AgentSessionDomainService {

    private final AgentSessionRepository sessionRepository;

    public AgentSession create(CreateAgentSessionCommand command) {
        Instant now = Instant.now();
        AgentSession session = AgentSession.builder()
                .id(UUID.randomUUID().toString())
                .ownerUserId(command.getOwnerUserId())
                .agentCode(command.getAgentCode())
                .status(SessionStatus.ACTIVE)
                .version(0)
                .createdAt(now)
                .updatedAt(now)
                .build();
        return sessionRepository.insert(session);
    }

    public AgentSession requireOwned(AgentSessionQuery query) {
        AgentSession session = sessionRepository.findById(query.getSessionId())
                .orElseThrow(() -> new AgentException(AgentErrorCode.SESSION_NOT_FOUND));
        if (!session.getOwnerUserId().equals(query.getOwnerUserId())) {
            throw new AgentException(AgentErrorCode.SESSION_FORBIDDEN);
        }
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new AgentException(AgentErrorCode.SESSION_CLOSED);
        }
        return session;
    }

    public AgentSession requireById(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new AgentException(AgentErrorCode.SESSION_NOT_FOUND));
    }

    public void activateRun(ActivateAgentRunCommand command) {
        if (!sessionRepository.activateRun(command)) {
            throw new AgentException(AgentErrorCode.ACTIVE_RUN_EXISTS);
        }
    }

    public void releaseRun(ReleaseAgentRunCommand command) {
        sessionRepository.releaseRun(command);
    }
}
