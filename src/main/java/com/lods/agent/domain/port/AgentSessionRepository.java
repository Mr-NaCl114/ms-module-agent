package com.lods.agent.domain.port;

import com.lods.agent.domain.model.session.ActivateAgentRunCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.AgentSessionQuery;
import com.lods.agent.domain.model.session.ReleaseAgentRunCommand;

import java.util.Optional;

/**
 * 会话持久化端口，由 infrastructure 实现。
 */
public interface AgentSessionRepository {

    AgentSession insert(AgentSession session);

    Optional<AgentSession> findById(String sessionId);

    Optional<AgentSession> findOwnedById(AgentSessionQuery query);

    boolean activateRun(ActivateAgentRunCommand command);

    boolean releaseRun(ReleaseAgentRunCommand command);
}
