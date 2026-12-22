package com.lods.agent.application.assembler;

import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.domain.model.run.AgentRun;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RunAssembler {
    RunResult toResult(AgentRun entity);
}
