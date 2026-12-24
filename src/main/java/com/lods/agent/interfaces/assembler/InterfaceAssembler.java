package com.lods.agent.interfaces.assembler;

import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventStreamQuery;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.model.session.CreateSessionCommand;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.interfaces.model.run.RunAccessInput;
import com.lods.agent.interfaces.model.run.RunEventView;
import com.lods.agent.interfaces.model.run.RunView;
import com.lods.agent.interfaces.model.session.SessionCreateInput;
import com.lods.agent.interfaces.model.session.SessionView;
import com.lods.agent.interfaces.model.turn.TurnAcceptedView;
import com.lods.agent.interfaces.model.turn.TurnCreateInput;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * 接口层与应用层之间的 MapStruct 转换器。
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InterfaceAssembler {

    @Mapping(target = "ownerUserId", source = "userId")
    CreateSessionCommand toCreateSessionCommand(SessionCreateInput input);

    SessionView toSessionView(SessionResult result);

    @Mapping(target = "ownerUserId", source = "userId")
    AcceptTurnCommand toAcceptTurnCommand(TurnCreateInput input);

    TurnAcceptedView toTurnAcceptedView(TurnAcceptedResult result);

    @Mapping(target = "ownerUserId", source = "userId")
    RunQuery toRunQuery(RunAccessInput input);

    RunView toRunView(RunResult result);

    @Mapping(target = "ownerUserId", source = "userId")
    RunEventStreamQuery toRunEventStreamQuery(RunAccessInput input);

    @Mapping(target = "schemaVersion", constant = "1")
    RunEventView toRunEventView(RunEventResult result);
}
