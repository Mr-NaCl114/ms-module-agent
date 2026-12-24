package com.lods.agent.application.port;

import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;

import java.util.function.Consumer;

/**
 * 实时事件广播端口，只做展示投影，不承担持久事实源。
 */
public interface AgentRunEventBrokerPort {

    void publish(RunEventResult event);

    AutoCloseable subscribe(RunEventSubscriptionCommand command, Consumer<RunEventResult> listener);
}
