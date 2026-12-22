package com.lods.agent.core.assembler;

import com.lods.agent.application.model.run.AgentExecutionContext;
import com.lods.agent.application.model.run.AgentExecutionOutcomeResult;
import com.lods.agent.application.model.run.ModelUsageResult;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.model.ModelUsage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.mapstruct.ReportingPolicy;

/**
 * application 与 core 契约之间的映射；仅该子包允许依赖 application。
 */
@Mapper(componentModel = "default", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AgentCoreAssembler {
    AgentCoreAssembler INSTANCE = Mappers.getMapper(AgentCoreAssembler.class);

    AgentExecutionRequest toRequest(AgentExecutionContext source);

    @Mapping(target = "promptTokens", expression = "java(source.promptTokens())")
    @Mapping(target = "completionTokens", expression = "java(source.completionTokens())")
    @Mapping(target = "totalTokens", expression = "java(source.totalTokens())")
    @Mapping(target = "nativeUsageJson", expression = "java(source.nativeUsageJson())")
    ModelUsageResult toResult(ModelUsage source);

    @Mapping(target = "kind", expression = "java(source.kind())")
    @Mapping(target = "finalText", expression = "java(source.finalText())")
    @Mapping(target = "finishReason", expression = "java(source.finishReason())")
    @Mapping(target = "pausedSessionEventId", expression = "java(source.pausedSessionEventId())")
    @Mapping(target = "awaitingToolCallKeys", expression = "java(source.awaitingToolCallKeys())")
    @Mapping(target = "usage", expression = "java(toResult(source.usage()))")
    @Mapping(target = "errorCode", expression = "java(source.errorCode() == null ? null : source.errorCode().code())")
    AgentExecutionOutcomeResult toResult(AgentExecutionOutcome source);
}
