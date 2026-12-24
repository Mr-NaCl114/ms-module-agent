package com.lods.agent.application.port;

/**
 * 后台运行投递端口，由受管线程池适配器实现。
 */
public interface AgentRunDispatcherPort {

    void dispatch(String runId);
}
