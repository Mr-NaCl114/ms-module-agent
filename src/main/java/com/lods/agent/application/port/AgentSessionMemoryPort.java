package com.lods.agent.application.port;

import com.lods.agent.application.model.session.CreateAgentMemorySessionCommand;

import java.time.Instant;

public interface AgentSessionMemoryPort {
    void create(CreateAgentMemorySessionCommand command);

    int deleteExpiredSessions(Instant before);
}
