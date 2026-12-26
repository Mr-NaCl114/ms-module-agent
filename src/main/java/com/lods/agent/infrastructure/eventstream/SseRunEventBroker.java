package com.lods.agent.infrastructure.eventstream;

import com.lods.agent.application.model.run.RunEventBrokerSubscription;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;
import com.lods.agent.application.port.AgentRunEventBrokerPort;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * 单实例实时事件广播器，保留活动 Run 的有界内存历史供首个 SSE 订阅快速接入。
 */
@Component
public class SseRunEventBroker implements AgentRunEventBrokerPort {

    private static final int MAX_HISTORY_EVENTS = 4096;
    private static final long TERMINAL_RETENTION_SECONDS = 60L;

    private final ConcurrentHashMap<String, RunHistory> histories =
            new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleanupExecutor =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "agent-sse-history-cleanup");
                thread.setDaemon(true);
                return thread;
            });

    @Override
    public void publish(RunEventResult event) {
        RunHistory history = histories.computeIfAbsent(
                event.getRunId(),
                ignored -> new RunHistory());
        List<Consumer<RunEventResult>> runListeners;
        synchronized (history) {
            if (event.getSeq() != null) {
                history.nextSeq = Math.max(history.nextSeq, event.getSeq() + 1L);
            }
            history.events.addLast(event);
            if (history.events.size() > MAX_HISTORY_EVENTS) {
                history.events.removeFirst();
                history.historyComplete = false;
            }
            runListeners = new ArrayList<>(history.listeners);
        }
        for (Consumer<RunEventResult> listener : runListeners) {
            listener.accept(event);
        }
        if (event.getType().isTerminal()) {
            synchronized (history) {
                history.terminal = true;
            }
            cleanupExecutor.schedule(() -> histories.remove(event.getRunId(), history),
                    TERMINAL_RETENTION_SECONDS,
                    TimeUnit.SECONDS);
        }
    }

    @Override
    public long nextSequence(String runId) {
        RunHistory history = histories.computeIfAbsent(
                runId,
                ignored -> new RunHistory());
        synchronized (history) {
            return history.nextSeq++;
        }
    }

    @Override
    public RunEventBrokerSubscription subscribe(
            RunEventSubscriptionCommand command,
            Consumer<RunEventResult> listener) {
        RunHistory history = histories.computeIfAbsent(
                command.getRunId(),
                ignored -> new RunHistory());
        List<RunEventResult> snapshot;
        boolean historyComplete;
        synchronized (history) {
            snapshot = List.copyOf(history.events);
            historyComplete = history.historyComplete && !snapshot.isEmpty();
            history.listeners.add(listener);
        }
        return RunEventBrokerSubscription.builder()
                .history(snapshot)
                .historyComplete(historyComplete)
                .close(() -> unsubscribe(command.getRunId(), history, listener))
                .build();
    }

    private void unsubscribe(
            String runId,
            RunHistory history,
            Consumer<RunEventResult> listener) {
        synchronized (history) {
            history.listeners.remove(listener);
            if (history.listeners.isEmpty()
                    && (history.events.isEmpty() || history.terminal)) {
                histories.remove(runId, history);
            }
        }
    }

    private static final class RunHistory {

        private final ArrayDeque<RunEventResult> events = new ArrayDeque<>();
        private final List<Consumer<RunEventResult>> listeners = new ArrayList<>();
        private long nextSeq = 1L;
        private boolean historyComplete = true;
        private boolean terminal;
    }
}
