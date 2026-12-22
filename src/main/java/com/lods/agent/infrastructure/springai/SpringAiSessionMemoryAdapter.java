package com.lods.agent.infrastructure.springai;

import com.lods.agent.application.port.AgentSessionMemoryPort;
import com.lods.agent.application.model.session.CreateAgentMemorySessionCommand;
import com.lods.agent.infrastructure.assembler.AgentInfrastructureAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.session.SessionService;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * 将 application 会话记忆 Port 适配到 Spring AI Session API。
 */
@Component
@RequiredArgsConstructor
public class SpringAiSessionMemoryAdapter implements AgentSessionMemoryPort {
    private final SessionService sessionService;
    private final AgentInfrastructureAssembler assembler;

    @Override
    public void create(CreateAgentMemorySessionCommand command) {
        sessionService.create(assembler.toSessionRequest(command));
    }

    @Override
    public int deleteExpiredSessions(Instant before) {
        return sessionService.deleteExpiredSessions(before);
    }
}
