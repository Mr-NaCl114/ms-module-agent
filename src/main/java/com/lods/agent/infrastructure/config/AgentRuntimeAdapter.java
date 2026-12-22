package com.lods.agent.infrastructure.config;

import com.lods.agent.application.port.AgentRuntimePort;
import com.lods.agent.application.model.runtime.AgentRuntimeSettings;
import com.lods.agent.infrastructure.assembler.AgentInfrastructureAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 将本地配置映射为 application 运行参数，避免 application 直接依赖配置类。
 */
@Component
@RequiredArgsConstructor
public class AgentRuntimeAdapter implements AgentRuntimePort {
    private final AgentProperties properties;
    private final AgentBeans.AgentRuntimeIdentity runtimeIdentity;
    private final AgentInfrastructureAssembler assembler;

    @Override
    public AgentRuntimeSettings settings() {
        return assembler.toSettings(properties);
    }

    @Override
    public String instanceId() {
        return runtimeIdentity.instanceId();
    }
}
