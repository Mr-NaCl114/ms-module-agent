package com.lods.agent.infrastructure.eventstream;

import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;
import com.lods.agent.application.port.AgentRunEventBrokerPort;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 单实例实时事件广播器；事实仍以数据库事件表为准，重连通过回放补齐。
 */
@Component
public class SseRunEventBroker implements AgentRunEventBrokerPort {

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Consumer<RunEventResult>>> listeners =
            new ConcurrentHashMap<>();

    @Override
    public void publish(RunEventResult event) {
        List<Consumer<RunEventResult>> runListeners = listeners.get(event.getRunId());
        if (ObjectUtils.isEmpty(runListeners)) {
            return;
        }
        for (Consumer<RunEventResult> listener : runListeners) {
            listener.accept(event);
        }
    }

    @Override
    public AutoCloseable subscribe(
            RunEventSubscriptionCommand command,
            Consumer<RunEventResult> listener) {
        CopyOnWriteArrayList<Consumer<RunEventResult>> runListeners =
                listeners.computeIfAbsent(command.getRunId(), ignored -> new CopyOnWriteArrayList<>());
        runListeners.add(listener);
        return () -> {
            runListeners.remove(listener);
            if (ObjectUtils.isEmpty(runListeners)) {
                listeners.remove(command.getRunId(), runListeners);
            }
        };
    }
}
