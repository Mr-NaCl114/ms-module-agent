package com.lods.agent.application.port;

import com.lods.agent.application.model.run.AgentDefinitionResult;

/**
 * Agent 定义快照端口，由基础设施配置或配置中心适配。
 */
public interface AgentDefinitionPort {

    AgentDefinitionResult resolve(String agentCode);
}
