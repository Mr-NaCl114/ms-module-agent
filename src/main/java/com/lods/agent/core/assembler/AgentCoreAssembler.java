package com.lods.agent.core.assembler;

import com.lods.agent.application.model.run.AgentExecutionOutcomeResult;
import com.lods.agent.application.model.run.AgentExecutionStartCommand;
import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.application.model.run.RunEventPayload;
import com.lods.agent.core.model.engine.AgentExecutionCommand;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.event.AgentCoreEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 应用层与独立 Agent 内核之间的纯 MapStruct 转换器。
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentCoreAssembler {

    AgentCoreAssembler INSTANCE = Mappers.getMapper(AgentCoreAssembler.class);

    AgentExecutionCommand toExecutionCommand(AgentExecutionStartCommand command);

    @Mapping(target = "payload", source = ".")
    @Mapping(target = "seq", ignore = true)
    AppendRunEventCommand toAppendRunEventCommand(AgentCoreEvent event);

    RunEventPayload toRunEventPayload(AgentCoreEvent event);

    AgentExecutionOutcomeResult toOutcomeResult(AgentExecutionOutcome outcome);
}
