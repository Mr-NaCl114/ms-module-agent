package com.lods.agent.application.port;

/**
 * Spring AI Session 元数据的 application 契约键。
 */
public final class AgentSessionMetadata {
    public static final String PRINCIPAL_NAME = "principalName";
    public static final String AGENT_NAME = "agentName";
    public static final String AGENT_VERSION = "agentVersion";
    public static final String AGENT_MODEL = "agentModel";

    private AgentSessionMetadata() {
    }
}
