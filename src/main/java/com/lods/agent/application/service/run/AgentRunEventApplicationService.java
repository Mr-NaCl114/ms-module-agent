package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.*;
import com.lods.agent.application.port.AgentRunEventBrokerPort;
import com.lods.agent.domain.model.run.AgentRunEventCursorQuery;
import com.lods.agent.domain.service.run.AgentRunEventDomainService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * 运行事件服务：持久化、发布、回放并执行主事件唯一事实源。
 */
@Service
@RequiredArgsConstructor
public class AgentRunEventApplicationService {

    private final AgentRunEventDomainService eventDomainService;
    private final AgentRunEventMutationService eventMutationService;
    private final AgentRunEventResultFactory resultFactory;
    private final AgentRunQueryService runQueryService;
    private final AgentRunEventBrokerPort brokerPort;

    public RunEventResult append(AppendRunEventCommand command) {
        if (command.getSeq() == null) {
            command.setSeq(nextSequence(command.getRunId()));
        }
        RunEventResult result = eventMutationService.append(command);
        publish(result);
        return result;
    }

    public void publish(RunEventResult result) {
        brokerPort.publish(result);
    }

    public long nextSequence(String runId) {
        return brokerPort.nextSequence(runId);
    }

    public List<RunEventResult> replay(RunEventCursorQuery query) {
        long afterSeq = ObjectUtils.defaultIfNull(query.getAfterSeq(), 0L);
        return eventDomainService.findAfter(AgentRunEventCursorQuery.builder()
                        .runId(query.getRunId())
                        .afterSeq(afterSeq)
                        .build())
                .stream()
                .map(resultFactory::create)
                .toList();
    }

    public AutoCloseable subscribe(
            RunEventStreamQuery query,
            Consumer<RunEventResult> listener) {
        runQueryService.get(RunQuery.builder()
                .runId(query.getRunId())
                .ownerUserId(query.getOwnerUserId())
                .build());
        long initialCursor = ObjectUtils.defaultIfNull(query.getAfterSeq(), 0L);
        AtomicLong deliveredSeq = new AtomicLong(initialCursor);
        AtomicBoolean buffering = new AtomicBoolean(true);
        Object deliveryLock = new Object();
        Queue<RunEventResult> liveBuffer = new ConcurrentLinkedQueue<>();
        Consumer<RunEventResult> deduplicated = event -> {
            if (ObjectUtils.isEmpty(event.getSeq())) {
                listener.accept(event);
                return;
            }
            long previous = deliveredSeq.get();
            if (event.getSeq() <= previous) {
                return;
            }
            if (deliveredSeq.compareAndSet(previous, event.getSeq())) {
                listener.accept(event);
            }
        };
        RunEventBrokerSubscription subscription = brokerPort.subscribe(
                RunEventSubscriptionCommand.builder()
                        .runId(query.getRunId())
                        .afterSeq(initialCursor)
                        .build(),
                event -> {
                    synchronized (deliveryLock) {
                        if (buffering.get()) {
                            liveBuffer.add(event);
                        } else {
                            deduplicated.accept(event);
                        }
                    }
                });
        int historyStart = subscription.isHistoryComplete()
                ? historyStart(subscription.getHistory(), initialCursor)
                : -1;
        if (historyStart >= 0) {
            subscription.getHistory()
                    .subList(historyStart, subscription.getHistory().size())
                    .forEach(deduplicated);
        } else {
            replay(RunEventCursorQuery.builder()
                    .runId(query.getRunId())
                    .afterSeq(initialCursor)
                    .build()).forEach(deduplicated);
        }
        synchronized (deliveryLock) {
            RunEventResult buffered;
            while ((buffered = liveBuffer.poll()) != null) {
                if (historyStart >= 0 || buffered.getSeq() != null) {
                    deduplicated.accept(buffered);
                }
            }
            buffering.set(false);
        }
        return subscription.getClose();
    }

    private int historyStart(List<RunEventResult> history, long afterSeq) {
        if (history.isEmpty()) {
            return -1;
        }
        if (afterSeq == 0L) {
            return 0;
        }
        int start = -1;
        for (int index = 0; index < history.size(); index++) {
            Long seq = history.get(index).getSeq();
            if (seq != null && seq <= afterSeq) {
                start = index + 1;
            }
        }
        return start;
    }
}
