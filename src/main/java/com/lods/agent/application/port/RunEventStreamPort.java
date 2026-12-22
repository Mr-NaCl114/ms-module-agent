package com.lods.agent.application.port;

import com.lods.agent.application.model.run.RunEventSubscriptionCommand;

import com.lods.agent.application.model.run.RunEventResult;

public interface RunEventStreamPort {
    void publish(RunEventResult event);

    Runnable subscribe(RunEventSubscriptionCommand command);
}
