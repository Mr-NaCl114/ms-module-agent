package com.lods.agent.application.port;

import com.lods.agent.application.model.run.AgentLoopCreateCommand;

import com.lods.agent.core.spi.AgentLoopPort;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;

public interface AgentLoopFactory {
    AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> create(AgentLoopCreateCommand command);
}
