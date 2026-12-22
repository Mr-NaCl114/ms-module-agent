package com.lods.agent.application.assembler;

import com.lods.agent.application.model.session.CloseSessionCommand;
import com.lods.agent.application.model.session.CreateAgentSessionData;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.domain.model.session.CloseAgentSessionCommand;
import com.lods.agent.domain.model.session.CreateAgentSessionCommand;
import com.lods.agent.domain.model.session.AgentSession;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SessionAssembler {
    SessionResult toResult(AgentSession entity);

    CreateAgentSessionCommand toCommand(CreateAgentSessionData source);

    CloseAgentSessionCommand toCommand(CloseSessionCommand source);
}
