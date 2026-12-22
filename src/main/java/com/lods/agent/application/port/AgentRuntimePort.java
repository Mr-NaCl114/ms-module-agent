package com.lods.agent.application.port;

import com.lods.agent.application.model.runtime.AgentRuntimeSettings;

public interface AgentRuntimePort {
    AgentRuntimeSettings settings();

    String instanceId();
}
