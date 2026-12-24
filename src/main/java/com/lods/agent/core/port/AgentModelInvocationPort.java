package com.lods.agent.core.port;

import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelResponse;

/**
 * 模型调用端口，由基础设施中的 Spring AI 适配器实现。
 */
public interface AgentModelInvocationPort {

    AgentModelResponse invoke(AgentModelInvocationCommand command);
}
