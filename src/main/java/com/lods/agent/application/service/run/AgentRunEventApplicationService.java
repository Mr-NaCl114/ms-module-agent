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
        RunEventResult result = eventMutationService.append(command);
        publish(result);
        return result;
    }

    public void publish(RunEventResult result) {
        brokerPort.publish(result);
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
        AtomicBoolean replaying = new AtomicBoolean(true);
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
        AutoCloseable subscription = brokerPort.subscribe(
                RunEventSubscriptionCommand.builder()
                        .runId(query.getRunId())
                        .afterSeq(initialCursor)
                        .build(),
                event -> {
                    if (replaying.get()) {
                        liveBuffer.add(event);
                    } else {
                        deduplicated.accept(event);
                    }
                });
        replay(RunEventCursorQuery.builder()
                .runId(query.getRunId())
                .afterSeq(initialCursor)
                .build()).forEach(deduplicated);
        replaying.set(false);
        RunEventResult buffered;
        while ((buffered = liveBuffer.poll()) != null) {
            deduplicated.accept(buffered);
        }
        return subscription;
    }
}
