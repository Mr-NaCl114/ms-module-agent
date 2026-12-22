package com.lods.agent.core.spi;

import com.lods.agent.core.model.model.AgentModelCall;
import com.lods.agent.core.model.model.AgentModelInvocationCommand;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.engine.AgentPausedTurnQuery;
import com.lods.agent.core.model.event.AgentRunEvent;
import com.lods.agent.core.model.engine.AgentExecutionRequest;
import com.lods.agent.core.model.tool.AgentToolExecutionCommand;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.model.tool.AgentToolInvocationCommand;
import com.lods.agent.core.model.context.PromptTokenEstimateQuery;

import java.util.function.Consumer;

public interface AgentLoopPort<M extends AgentModelTurn, T extends AgentToolExecutionResult> {
    M callModel(AgentModelInvocationCommand command);

    M pausedTurn(AgentPausedTurnQuery query);

    T executeTools(AgentToolInvocationCommand command);

    int estimatePromptTokens(PromptTokenEstimateQuery query);
}
