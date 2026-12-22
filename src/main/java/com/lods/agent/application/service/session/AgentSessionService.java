package com.lods.agent.application.service.session;

import com.lods.agent.application.model.session.CloseSessionCommand;
import com.lods.agent.application.model.session.CreateAgentSessionData;
import com.lods.agent.application.model.session.CreateSessionCommand;
import com.lods.agent.application.model.session.SessionQuery;
import com.lods.agent.application.model.session.SessionResult;

import com.lods.agent.application.assembler.SessionAssembler;
import com.lods.agent.application.port.AgentRuntimePort;
import com.lods.agent.application.model.runtime.AgentRuntimeSettings;
import com.lods.agent.application.port.AgentSessionMemoryPort;
import com.lods.agent.application.port.AgentSessionMetadata;
import com.lods.agent.application.model.session.CreateAgentMemorySessionCommand;
import com.lods.agent.application.model.provider.ProviderAvailabilityQuery;
import com.lods.agent.application.model.provider.ResolvedProviderResult;
import com.lods.agent.application.model.definition.AgentDefinitionResult;
import com.lods.agent.application.service.definition.AgentDefinitionService;
import com.lods.agent.application.service.provider.ProviderService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.model.session.CloseAgentSessionCommand;
import com.lods.agent.domain.model.session.CreateAgentSessionCommand;
import com.lods.agent.domain.model.session.OwnedSessionQuery;
import com.lods.agent.domain.model.session.RequireOwnedSessionQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 会话创建、查询、归属校验和关闭。
 * 核心跳转：Session Controller -> {@link AgentSessionService} -> {@link AgentSessionDomainService}。
 */
@Service
@RequiredArgsConstructor
public class AgentSessionService {

    private final AgentSessionDomainService domainService;
    private final SessionAssembler assembler;
    private final ProviderService providerService;
    private final AgentDefinitionService definitionService;
    private final AgentSessionMemoryPort sessionMemoryPort;
    private final AgentRuntimePort runtimePort;
    private final Clock clock;

    @Transactional
    public SessionResult create(CreateSessionCommand command) {
        AgentRuntimeSettings settings = runtimePort.settings();
        AgentDefinitionResult definition = definitionService.requireEnabledDefault();
        ResolvedProviderResult provider = providerService.resolveProvider(
                new ProviderAvailabilityQuery(command.getProviderId(), command.getUserId()));
        LocalDateTime now = LocalDateTime.now(clock);
        String sessionId = UUID.randomUUID().toString();

        sessionMemoryPort.create(new CreateAgentMemorySessionCommand(
                sessionId,
                settings.getSessionTtl(),
                Map.of(
                        AgentSessionMetadata.PRINCIPAL_NAME, String.valueOf(command.getUserId()),
                        AgentSessionMetadata.AGENT_NAME, definition.getAgentCode(),
                        AgentSessionMetadata.AGENT_VERSION, String.valueOf(definition.getVersion()),
                        AgentSessionMetadata.AGENT_MODEL, provider.getModel())));

        CreateAgentSessionCommand domainCommand = assembler.toCommand(
                CreateAgentSessionData.builder()
                        .id(sessionId)
                        .ownerUserId(command.getUserId())
                        .providerId(provider.getId())
                        .agentDefinitionId(definition.getId())
                        .title(command.getTitle())
                        .now(now)
                        .timeToLive(settings.getSessionTtl())
                        .agentVersion(definition.getVersion())
                        .agentCode(definition.getAgentCode())
                        .model(provider.getModel())
                        .build());
        return assembler.toResult(domainService.create(domainCommand));
    }

    public List<SessionResult> list(Long userId) {
        return domainService.listOwned(new OwnedSessionQuery(userId, 100)).stream()
                .map(assembler::toResult).toList();
    }

    public SessionResult get(SessionQuery query) {
        return requireOwned(query);
    }

    public SessionResult requireOwned(SessionQuery query) {
        return assembler.toResult(domainService.requireOwned(new RequireOwnedSessionQuery(
                query.getUserId(), query.getSessionId(), LocalDateTime.now(clock))));
    }

    @Transactional
    public void close(CloseSessionCommand command) {
        domainService.close(assembler.toCommand(new CloseSessionCommand(
                command.getUserId(), command.getSessionId(), LocalDateTime.now(clock))));
    }
}
