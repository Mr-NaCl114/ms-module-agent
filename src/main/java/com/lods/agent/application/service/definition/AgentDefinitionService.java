package com.lods.agent.application.service.definition;

import com.lods.agent.application.model.definition.AgentDefinitionResult;
import com.lods.agent.application.model.definition.UpdateAgentDefinitionCommand;

import com.lods.agent.application.assembler.AgentDefinitionAssembler;
import com.lods.agent.domain.model.definition.AgentDefinition;
import com.lods.agent.domain.service.definition.AgentDefinitionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * 默认 Agent 定义查询与配置更新。
 * 核心跳转：AgentDefinitionController -> {@link AgentDefinitionService} -> {@link AgentDefinitionDomainService}。
 */
@Service
@RequiredArgsConstructor
public class AgentDefinitionService {

    private final AgentDefinitionDomainService domainService;
    private final AgentDefinitionAssembler assembler;
    private final Clock clock;

    public AgentDefinitionResult get() {
        return assembler.toResult(domainService.requireDefault());
    }

    public AgentDefinitionResult requireEnabledDefault() {
        return assembler.toResult(domainService.requireEnabledDefault());
    }

    @Transactional
    public AgentDefinitionResult update(UpdateAgentDefinitionCommand command) {
        command.setNow(LocalDateTime.now(clock));
        return assembler.toResult(domainService.upsertDefault(
                assembler.toCommand(command)));
    }
}
