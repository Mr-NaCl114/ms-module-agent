package com.lods.agent.application.assembler;

import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.model.session.CreateSessionCommand;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.CreateAgentSessionCommand;
import com.lods.agent.domain.model.turn.CreateAgentTurnCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * 应用层与领域层之间的 MapStruct 转换器。
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ApplicationAssembler {

    CreateAgentSessionCommand toCreateSessionCommand(CreateSessionCommand command);

    SessionResult toSessionResult(AgentSession session);

    @Mapping(target = "requestHash", ignore = true)
    CreateAgentTurnCommand toCreateTurnCommand(AcceptTurnCommand command);

    @Mapping(target = "eventsUrl", ignore = true)
    RunResult toRunResult(AgentRun run);

    @Mapping(target = "data", ignore = true)
    RunEventResult toRunEventResult(AgentRunEvent event);

}
