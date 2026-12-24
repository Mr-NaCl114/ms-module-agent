package com.lods.agent.infrastructure.assembler;

import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * 持久化 Row 与领域对象之间的 MapStruct 转换器。
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PersistenceAssembler {

    AgentSessionRow toRow(AgentSession session);

    AgentSession toDomain(AgentSessionRow row);

    AgentTurnRow toRow(AgentTurn turn);

    AgentTurn toDomain(AgentTurnRow row);

    AgentRunRow toRow(AgentRun run);

    AgentRun toDomain(AgentRunRow row);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "payloadJson", source = "payload")
    AgentRunEventRow toRow(AgentRunEvent event);

    @Mapping(target = "payload", source = "payloadJson")
    AgentRunEvent toDomain(AgentRunEventRow row);
}
