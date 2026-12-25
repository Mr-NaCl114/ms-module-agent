package com.lods.agent.domain.service.session;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.model.session.*;
import com.lods.agent.domain.port.AgentSessionRepository;
import com.lods.agent.model.session.SessionStatus;
import com.lods.types.error.ProjectException;
import com.lods.util.SnowflakeId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

/**
 * 会话原子领域规则，负责创建、归属校验和唯一活动运行槽。
 */
@Service
@RequiredArgsConstructor
public class AgentSessionDomainService {

    private final AgentSessionRepository sessionRepository;
    private final Clock clock;

    public AgentSession create(CreateAgentSessionCommand command) {
        Instant now = clock.instant();
        AgentSession session = AgentSession.builder()
                .id(SnowflakeId.nextId())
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
                .orElseThrow(() -> ProjectException.of(AgentErrorCode.SESSION_NOT_FOUND));
        if (!session.getOwnerUserId().equals(query.getOwnerUserId())) {
            throw ProjectException.of(AgentErrorCode.SESSION_FORBIDDEN);
        }
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw ProjectException.of(AgentErrorCode.SESSION_CLOSED);
        }
        return session;
    }

    public AgentSession requireById(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> ProjectException.of(AgentErrorCode.SESSION_NOT_FOUND));
    }

    public void activateRun(ActivateAgentRunCommand command) {
        if (!sessionRepository.activateRun(command)) {
            throw ProjectException.of(AgentErrorCode.ACTIVE_RUN_EXISTS);
        }
    }

    public void releaseRun(ReleaseAgentRunCommand command) {
        sessionRepository.releaseRun(command);
    }
}
