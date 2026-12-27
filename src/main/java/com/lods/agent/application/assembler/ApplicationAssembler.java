package com.lods.agent.application.assembler;

import com.lods.agent.application.model.run.*;
import com.lods.agent.application.model.session.CreateSessionCommand;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.run.AgentRunTransitionCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.CreateAgentSessionCommand;
import com.lods.agent.domain.model.session.ReleaseAgentRunCommand;
import com.lods.agent.domain.model.turn.AgentTurnStatusCommand;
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

    CreateAgentTurnCommand toCreateTurnCommand(AcceptTurnCommand command);

    @Mapping(target = "eventsUrl", ignore = true)
    RunResult toRunResult(AgentRun run);

    @Mapping(target = "data", ignore = true)
    RunEventResult toRunEventResult(AgentRunEvent event);

    @Mapping(target = "expectedState", source = "expectedRunState")
    @Mapping(target = "targetState", source = "targetRunState")
    @Mapping(target = "errorCode", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    AgentRunTransitionCommand toRunTransitionCommand(AgentRunStartCommand command);

    @Mapping(target = "errorCode", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    @Mapping(target = "occurredAt", source = "event.occurredAt")
    AgentRunTransitionCommand toRunTransitionCommand(AgentRunProgressCommand command);

    @Mapping(target = "errorMessage", source = "transitionErrorMessage")
    AgentRunTransitionCommand toRunTransitionCommand(AgentRunFinalizationCommand command);

    @Mapping(target = "status", source = "targetTurnStatus")
    @Mapping(target = "responseText", ignore = true)
    @Mapping(target = "errorCode", ignore = true)
    AgentTurnStatusCommand toTurnStatusCommand(AgentRunStartCommand command);

    @Mapping(target = "status", source = "turnStatus")
    @Mapping(target = "responseText", source = "finalText")
    AgentTurnStatusCommand toTurnStatusCommand(AgentRunFinalizationCommand command);

    ReleaseAgentRunCommand toReleaseAgentRunCommand(AgentRunFinalizationCommand command);

    @Mapping(target = "type", source = "eventType")
    @Mapping(target = "payload", source = "eventPayload")
    @Mapping(target = "seq", ignore = true)
    AppendRunEventCommand toRunStartedEventCommand(AgentRunStartCommand command);

    @Mapping(target = "type", source = "eventType")
    @Mapping(target = "payload", source = "command")
    @Mapping(target = "seq", ignore = true)
    AppendRunEventCommand toRunFinishedEventCommand(
            AgentRunFinalizationCommand command);

    @Mapping(target = "delta", ignore = true)
    @Mapping(target = "toolName", ignore = true)
    @Mapping(target = "toolCallId", ignore = true)
    @Mapping(target = "toolResult", ignore = true)
    RunEventPayload toRunEventPayload(AgentRunFinalizationCommand command);

}
