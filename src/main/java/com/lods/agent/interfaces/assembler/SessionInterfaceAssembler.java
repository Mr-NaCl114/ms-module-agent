package com.lods.agent.interfaces.assembler;

import com.lods.agent.application.model.session.ActiveRunSnapshotResult;
import com.lods.agent.application.model.session.CreateSessionCommand;
import com.lods.agent.application.model.session.CloseSessionCommand;
import com.lods.agent.application.model.session.MessageDeltaQuery;
import com.lods.agent.application.model.session.MessageDeltaResult;
import com.lods.agent.application.model.session.MessageResult;
import com.lods.agent.application.model.session.SessionQuery;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.model.session.SessionSnapshotQuery;
import com.lods.agent.application.model.session.SessionSnapshotResult;
import com.lods.agent.application.model.session.ToolActivityResult;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.interfaces.model.session.ActiveRunSnapshotView;
import com.lods.agent.interfaces.model.session.MessageDeltaView;
import com.lods.agent.interfaces.model.session.MessageView;
import com.lods.agent.interfaces.model.session.SessionAccessInput;
import com.lods.agent.interfaces.model.session.SessionCreateInput;
import com.lods.agent.interfaces.model.session.SessionMessageInput;
import com.lods.agent.interfaces.model.session.SessionSnapshotView;
import com.lods.agent.interfaces.model.session.SessionView;
import com.lods.agent.interfaces.model.session.ToolActivityView;
import com.lods.agent.interfaces.model.turn.TurnAcceptedView;
import com.lods.agent.interfaces.model.turn.TurnCreateInput;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = ProviderInterfaceAssembler.class)
public interface SessionInterfaceAssembler {
    @Mapping(target = "title", source = "request.title")
    @Mapping(target = "providerId", source = "request.providerId")
    CreateSessionCommand toCommand(SessionCreateInput source);

    @Mapping(target = "content", source = "request.content")
    @Mapping(target = "providerCredential", source = "request.providerKeyEnvelope")
    @Mapping(target = "requestHash", ignore = true)
    @Mapping(target = "turnId", ignore = true)
    @Mapping(target = "runId", ignore = true)
    @Mapping(target = "ownerInstance", ignore = true)
    @Mapping(target = "now", ignore = true)
    @Mapping(target = "deadline", ignore = true)
    @Mapping(target = "leaseDuration", ignore = true)
    AcceptTurnCommand toCommand(TurnCreateInput source);

    SessionQuery toQuery(SessionAccessInput source);

    SessionSnapshotQuery toSnapshotQuery(SessionAccessInput source);

    @Mapping(target = "now", ignore = true)
    CloseSessionCommand toCloseCommand(SessionAccessInput source);

    MessageDeltaQuery toQuery(SessionMessageInput source);

    SessionView toView(SessionResult source);

    List<SessionView> toViews(List<SessionResult> sources);

    MessageView toView(MessageResult source);

    ToolActivityView toView(ToolActivityResult source);

    ActiveRunSnapshotView toView(ActiveRunSnapshotResult source);

    MessageDeltaView toView(MessageDeltaResult source);

    SessionSnapshotView toView(SessionSnapshotResult source);

    @Mapping(target = "eventsUrl", expression =
            "java(\"/api/ai/runs/\" + source.getRunId() + \"/events\")")
    TurnAcceptedView toView(TurnAcceptedResult source);
}
