package com.lods.agent.core.model.engine;

import com.lods.agent.core.model.event.AgentRunEvent;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.model.tool.ToolDecisionCommand;

import com.lods.agent.core.spi.AgentLoopPort;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.function.Consumer;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentKernelResumeCommand<M extends AgentModelTurn, T extends AgentToolExecutionResult> {
    private AgentExecutionRequest request;
    private String pausedSessionEventId;
    private List<ToolDecisionCommand> decisions;
    private AgentLoopPort<M, T> loop;
    private Consumer<AgentRunEvent> eventSink;
}
