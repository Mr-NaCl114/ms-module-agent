package com.lods.agent.infrastructure.config;

import com.lods.agent.application.model.run.AgentDefinitionResult;
import com.lods.agent.application.port.AgentDefinitionPort;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 从配置属性读取当前 Agent 定义快照。
 */
@Component
@RequiredArgsConstructor
public class AgentDefinitionPropertiesAdapter implements AgentDefinitionPort {

    private final AgentProperties properties;

    @Override
    public AgentDefinitionResult resolve(String agentCode) {
        AgentProperties.DefinitionProperties definition = properties.getDefinition();
        if (agentCode != null
                && !agentCode.isBlank()
                && !definition.getAgentCode().equals(agentCode)) {
            throw new AgentException(AgentErrorCode.PARAMETER_INVALID, "未知的 Agent 定义");
        }
        return AgentDefinitionResult.builder()
                .agentCode(definition.getAgentCode())
                .systemPrompt(definition.getSystemPrompt())
                .toolPrompt(definition.getToolPrompt())
                .demoToolEnabled(definition.getDemoToolEnabled())
                .build();
    }
}
