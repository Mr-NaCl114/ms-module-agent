package com.lods.agent.infrastructure.assembler;

import com.lods.agent.application.model.runtime.AgentRuntimeSettings;
import com.lods.agent.application.model.session.CreateAgentMemorySessionCommand;
import com.lods.agent.application.model.provider.ProviderCredential;
import com.lods.agent.domain.model.provider.ProviderCredentialEnvelope;
import com.lods.agent.infrastructure.config.AgentProperties;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.ai.session.CreateSessionRequest;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentInfrastructureAssembler {
    AgentRuntimeSettings toSettings(AgentProperties source);

    ProviderCredentialEnvelope toDomain(ProviderCredential source);

    @Mapping(target = "id", source = "sessionId")
    CreateSessionRequest toSessionRequest(CreateAgentMemorySessionCommand source);
}
