package com.lods.agent.application.assembler;

import com.lods.agent.application.model.provider.ProviderResult;
import com.lods.agent.application.model.provider.ProviderWriteCommand;
import com.lods.agent.application.model.provider.ResolvedProviderResult;
import com.lods.agent.domain.model.provider.AgentModelProvider;
import com.lods.agent.domain.model.provider.ProviderConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProviderAssembler {
    @Mapping(target = "isDefault", source = "default")
    ProviderResult toResult(AgentModelProvider entity);

    List<ProviderResult> toResults(List<AgentModelProvider> entities);

    ResolvedProviderResult toResolved(AgentModelProvider entity);

    ProviderConfiguration toConfiguration(ProviderWriteCommand source);
}
