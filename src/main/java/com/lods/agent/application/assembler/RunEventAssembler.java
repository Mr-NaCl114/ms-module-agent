package com.lods.agent.application.assembler;

import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.domain.model.run.AgentRunEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RunEventAssembler {
    @Mapping(target = "sessionId", ignore = true)
    @Mapping(target = "turnId", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "schemaVersion", ignore = true)
    @Mapping(target = "occurredAt", ignore = true)
    @Mapping(target = "data", ignore = true)
    RunEventResult toResult(AgentRunEvent source);
}
