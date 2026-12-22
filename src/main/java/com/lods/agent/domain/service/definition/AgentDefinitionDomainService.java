package com.lods.agent.domain.service.definition;

import com.lods.agent.domain.model.definition.SaveAgentDefinitionCommand;
import com.lods.agent.domain.model.definition.UpsertAgentDefinitionCommand;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.definition.AgentDefinition;
import com.lods.agent.infrastructure.model.definition.PersistAgentDefinitionCommand;
import com.lods.agent.infrastructure.repo.AgentDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 默认 Agent 定义持久化。
 * 核心跳转：{@link com.lods.agent.application.service.definition.AgentDefinitionService} -> {@link AgentDefinitionDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class AgentDefinitionDomainService {
    private static final String SYSTEM_KEY = "DEFAULT";
    private final AgentDefinitionRepository repository;
    private final AgentPersistenceAssembler assembler;

    public AgentDefinition findDefault() {
        return assembler.toModel(repository.findDefault(SYSTEM_KEY));
    }

    public AgentDefinition findById(Long id) {
        return assembler.toModel(repository.findById(id));
    }

    public AgentDefinition requireDefault() {
        AgentDefinition definition = findDefault();
        if (definition == null) {
            throw new AgentException(AgentErrorCode.AGENT_NOT_CONFIGURED);
        }
        return definition;
    }

    public AgentDefinition requireEnabledDefault() {
        AgentDefinition definition = findDefault();
        if (definition == null || !Boolean.TRUE.equals(definition.getEnabled())) {
            throw new AgentException(AgentErrorCode.AGENT_NOT_CONFIGURED);
        }
        return definition;
    }

    public AgentDefinition upsertDefault(UpsertAgentDefinitionCommand command) {
        AgentDefinition definition = findDefault();
        if (definition == null) {
            definition = new AgentDefinition();
            definition.setSystemKey(SYSTEM_KEY);
            definition.setAgentCode("default");
            definition.setVersion(0);
            definition.setCreatedAt(command.getNow());
        }
        definition.setName(command.getName());
        definition.setRoleDescription(command.getRoleDescription());
        definition.setSystemPrompt(command.getSystemPrompt());
        definition.setToolPrompt(command.getToolPrompt());
        definition.setEnabled(command.getEnabled());
        definition.setUpdatedAt(command.getNow());
        definition.setVersion(definition.getVersion() + 1);
        save(new SaveAgentDefinitionCommand(definition));
        return definition;
    }

    public void save(SaveAgentDefinitionCommand command) {
        repository.save(new PersistAgentDefinitionCommand(
                assembler.toRow(command.getDefinition())));
    }
}
