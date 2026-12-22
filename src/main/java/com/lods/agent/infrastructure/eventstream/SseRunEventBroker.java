package com.lods.agent.infrastructure.eventstream;

import com.lods.agent.application.port.RunEventStreamPort;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.core.model.event.AgentEventType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Component
public class SseRunEventBroker implements RunEventStreamPort {

    private final Map<String, CopyOnWriteArrayList<Consumer<RunEventResult>>> subscribers = new ConcurrentHashMap<>();
    private final Map<String, Object> locks = new ConcurrentHashMap<>();

    @Override
    public Runnable subscribe(RunEventSubscriptionCommand command) {
        String runId = command.getRunId();
        synchronized (lock(runId)) {
            for (RunEventResult event : command.getReplay().get()) {
                command.getConsumer().accept(event);
            }
            subscribers.computeIfAbsent(runId, ignored -> new CopyOnWriteArrayList<>())
                    .add(command.getConsumer());
            return () -> remove(runId, command.getConsumer());
        }
    }

    @Override
    public void publish(RunEventResult event) {
        synchronized (lock(event.getRunId())) {
            for (Consumer<RunEventResult> consumer :
                    subscribers.getOrDefault(event.getRunId(), new CopyOnWriteArrayList<>())) {
                try {
                    consumer.accept(event);
                } catch (Exception ex) {
                    remove(event.getRunId(), consumer);
                }
            }
        }
    }

    @Scheduled(fixedDelay = 15_000)
    public void heartbeat() {
        subscribers.forEach((runId, consumers) -> {
            synchronized (lock(runId)) {
                RunEventResult heartbeat = new RunEventResult(
                        UUID.randomUUID().toString(), null, null, null, runId,
                        AgentEventType.HEARTBEAT, 1, Instant.now(), Map.of());
                for (Consumer<RunEventResult> consumer : consumers) {
                    try {
                        consumer.accept(heartbeat);
                    } catch (Exception ex) {
                        remove(runId, consumer);
                    }
                }
            }
        });
    }

    private Object lock(String runId) {
        return locks.computeIfAbsent(runId, ignored -> new Object());
    }

    private void remove(String runId, Consumer<RunEventResult> consumer) {
        CopyOnWriteArrayList<Consumer<RunEventResult>> list = subscribers.get(runId);
        if (list != null) {
            list.remove(consumer);
            if (list.isEmpty()) {
                subscribers.remove(runId);
            }
        }
    }
}
