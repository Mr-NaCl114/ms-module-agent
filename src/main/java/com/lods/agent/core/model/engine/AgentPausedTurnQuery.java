package com.lods.agent.core.model.engine;

import com.lods.agent.core.model.event.AgentRunEvent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.function.Consumer;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentPausedTurnQuery {
    private AgentExecutionRequest request;
    private String responseHandle;
    private Consumer<AgentRunEvent> eventSink;
}
