package com.lods.agent.core.model.model;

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
public class AgentModelInvocationCommand {
    private AgentModelCall call;
    private Consumer<AgentRunEvent> eventSink;
}
