package com.lods.agent.core.port;

import com.lods.agent.core.model.event.AgentCoreEvent;

/**
 * 内核事件出口，由应用层提供实现以持久化并投影事件。
 */
@FunctionalInterface
public interface AgentEventSink {

    void emit(AgentCoreEvent event);
}
