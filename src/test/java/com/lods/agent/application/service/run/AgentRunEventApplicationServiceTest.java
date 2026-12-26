package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.RunEventBrokerSubscription;
import com.lods.agent.application.model.run.RunEventCursorQuery;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventStreamQuery;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.port.AgentRunEventBrokerPort;
import com.lods.agent.model.run.RunEventType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

class AgentRunEventApplicationServiceTest {

    @Test
    void replaysCompleteBrokerHistoryWithUniqueDeltasBeforeLiveStream() {
        FakeBroker broker = new FakeBroker(
                List.of(
                        persisted(1L, RunEventType.RUN_STARTED),
                        delta(2L, "你"),
                        delta(3L, "好")),
                true);
        TestApplicationService service =
                new TestApplicationService(broker, List.of(), null);
        List<RunEventResult> delivered = new ArrayList<>();

        service.subscribe(query(0L), delivered::add);

        assertThat(service.replayCalls).isZero();
        assertThat(delivered).extracting(RunEventResult::getSeq)
                .containsExactly(1L, 2L, 3L);
        assertThat(delivered).filteredOn(event ->
                        event.getType() == RunEventType.MODEL_TEXT_DELTA)
                .extracting(event -> event.getData().get("delta"))
                .containsExactly("你", "好");

        broker.emit(delta(4L, "！"));
        assertThat(delivered.getLast().getSeq()).isEqualTo(4L);
        assertThat(delivered.getLast().getData().get("delta")).isEqualTo("！");
    }

    @Test
    void fallsBackToDatabaseReplayAndDropsOlderBufferedDeltas() {
        FakeBroker broker = new FakeBroker(List.of(), false);
        TestApplicationService service = new TestApplicationService(
                broker,
                List.of(persisted(3L, RunEventType.MODEL_COMPLETED)),
                delta(2L, "回放期间"));
        List<RunEventResult> delivered = new ArrayList<>();

        service.subscribe(query(0L), delivered::add);

        assertThat(service.replayCalls).isEqualTo(1);
        assertThat(delivered).extracting(RunEventResult::getSeq)
                .containsExactly(3L);

        broker.emit(delta(4L, "后续"));
        assertThat(delivered).extracting(RunEventResult::getSeq)
                .containsExactly(3L, 4L);
        assertThat(delivered.getLast().getData().get("delta")).isEqualTo("后续");
    }

    private RunEventStreamQuery query(long afterSeq) {
        return RunEventStreamQuery.builder()
                .runId("run-1")
                .ownerUserId(1L)
                .afterSeq(afterSeq)
                .build();
    }

    private static RunEventResult delta(long seq, String delta) {
        return RunEventResult.builder()
                .runId("run-1")
                .seq(seq)
                .type(RunEventType.MODEL_TEXT_DELTA)
                .data(Map.of("delta", delta))
                .build();
    }

    private static RunEventResult persisted(Long seq, RunEventType type) {
        return RunEventResult.builder()
                .runId("run-1")
                .seq(seq)
                .type(type)
                .data(Map.of())
                .build();
    }

    private static final class TestApplicationService
            extends AgentRunEventApplicationService {

        private final FakeBroker broker;
        private final List<RunEventResult> replayEvents;
        private final RunEventResult eventDuringReplay;
        private int replayCalls;

        private TestApplicationService(
                FakeBroker broker,
                List<RunEventResult> replayEvents,
                RunEventResult eventDuringReplay) {
            super(null, null, null, new NoopRunQueryService(), broker);
            this.broker = broker;
            this.replayEvents = replayEvents;
            this.eventDuringReplay = eventDuringReplay;
        }

        @Override
        public List<RunEventResult> replay(RunEventCursorQuery query) {
            replayCalls++;
            if (eventDuringReplay != null) {
                broker.emit(eventDuringReplay);
            }
            return replayEvents;
        }
    }

    private static final class NoopRunQueryService extends AgentRunQueryService {

        private NoopRunQueryService() {
            super(null, null, null);
        }

        @Override
        public RunResult get(RunQuery query) {
            return RunResult.builder()
                    .id("run-1")
                    .build();
        }
    }

    private static final class FakeBroker implements AgentRunEventBrokerPort {

        private final List<RunEventResult> history;
        private final boolean historyComplete;
        private final AtomicLong nextSeq = new AtomicLong(2L);
        private Consumer<RunEventResult> listener;

        private FakeBroker(
                List<RunEventResult> history,
                boolean historyComplete) {
            this.history = history;
            this.historyComplete = historyComplete;
        }

        @Override
        public void publish(RunEventResult event) {
        }

        @Override
        public long nextSequence(String runId) {
            return nextSeq.getAndIncrement();
        }

        @Override
        public RunEventBrokerSubscription subscribe(
                RunEventSubscriptionCommand command,
                Consumer<RunEventResult> listener) {
            this.listener = listener;
            return RunEventBrokerSubscription.builder()
                    .history(history)
                    .historyComplete(historyComplete)
                    .close(() -> {
                    })
                    .build();
        }

        private void emit(RunEventResult event) {
            listener.accept(event);
        }
    }
}
