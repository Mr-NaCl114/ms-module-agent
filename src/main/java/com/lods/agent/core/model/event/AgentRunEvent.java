package com.lods.agent.core.model.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.Map;

@Getter
@AllArgsConstructor
@Accessors(fluent = true)
public class AgentRunEvent {
    private final AgentEventType type;
    private final Map<String, Object> data;

    public static AgentRunEvent of(AgentEventType type) {
        return new AgentRunEvent(type, Map.of());
    }

    public static AgentRunEvent of(AgentEventType type, Map<String, Object> data) {
        return new AgentRunEvent(type, data);
    }
}
