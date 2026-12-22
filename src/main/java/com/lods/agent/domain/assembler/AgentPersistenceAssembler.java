package com.lods.agent.domain.assembler;

import com.lods.agent.domain.model.approval.AgentApproval;
import com.lods.agent.domain.model.definition.AgentDefinition;
import com.lods.agent.domain.model.provider.AgentModelProvider;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.session.MessageSync;
import com.lods.agent.infrastructure.model.approval.AgentApprovalRow;
import com.lods.agent.infrastructure.model.definition.AgentDefinitionRow;
import com.lods.agent.infrastructure.model.provider.AgentModelProviderRow;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import com.lods.agent.infrastructure.model.session.MessageSyncRow;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Agent 领域模型与基础设施持久化模型之间的隐式转换。
 * 核心跳转：domain service -> {@link AgentPersistenceAssembler} -> infrastructure repo。
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentPersistenceAssembler {
    AgentApprovalRow toRow(AgentApproval source);

    AgentApproval toModel(AgentApprovalRow source);

    AgentDefinitionRow toRow(AgentDefinition source);

    AgentDefinition toModel(AgentDefinitionRow source);

    AgentModelProviderRow toRow(AgentModelProvider source);

    AgentModelProvider toModel(AgentModelProviderRow source);

    AgentRunRow toRow(AgentRun source);

    AgentRun toModel(AgentRunRow source);

    AgentRunEventRow toRow(AgentRunEvent source);

    AgentRunEvent toModel(AgentRunEventRow source);

    AgentSessionRow toRow(AgentSession source);

    AgentSession toModel(AgentSessionRow source);

    AgentTurnRow toRow(AgentTurn source);

    AgentTurn toModel(AgentTurnRow source);

    MessageSync toModel(MessageSyncRow source);

    List<MessageSync> toMessages(List<MessageSyncRow> sources);
}
