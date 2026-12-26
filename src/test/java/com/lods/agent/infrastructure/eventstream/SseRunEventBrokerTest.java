package com.lods.agent.infrastructure.eventstream;

import com.lods.agent.application.model.run.RunEventBrokerSubscription;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.run.RunEventSubscriptionCommand;
import com.lods.agent.model.run.RunEventType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SseRunEventBrokerTest {

    @Test
    void allocatesUniqueSequencesAndReplaysBufferedDeltasBeforeLiveEvents() {
        SseRunEventBroker broker = new SseRunEventBroker();
        broker.publish(result(1L, RunEventType.RUN_STARTED, Map.of()));
        long second = broker.nextSequence("run-1");
        long third = broker.nextSequence("run-1");
        broker.publish(result(second, RunEventType.MODEL_TEXT_DELTA, Map.of("delta", "你")));
        broker.publish(result(third, RunEventType.MODEL_TEXT_DELTA, Map.of("delta", "好")));
        List<RunEventResult> live = new ArrayList<>();

        RunEventBrokerSubscription subscription = broker.subscribe(
                RunEventSubscriptionCommand.builder()
                        .runId("run-1")
                        .afterSeq(0L)
                        .build(),
                live::add);

        assertThat(List.of(second, third)).containsExactly(2L, 3L);
        assertThat(subscription.isHistoryComplete()).isTrue();
        assertThat(subscription.getHistory()).extracting(RunEventResult::getSeq)
                .containsExactly(1L, 2L, 3L);

        long liveSeq = broker.nextSequence("run-1");
        broker.publish(result(liveSeq, RunEventType.MODEL_TEXT_DELTA, Map.of("delta", "！")));
        assertThat(live).singleElement().satisfies(event -> {
            assertThat(event.getSeq()).isEqualTo(4L);
            assertThat(event.getData().get("delta")).isEqualTo("！");
        });
    }

    @Test
    void retainsTerminalHistoryForLateFirstSubscriber() {
        SseRunEventBroker broker = new SseRunEventBroker();
        broker.publish(result(1L, RunEventType.RUN_STARTED, Map.of()));
        broker.publish(result(2L, RunEventType.MODEL_TEXT_DELTA, Map.of("delta", "你好")));
        broker.publish(result(3L, RunEventType.RUN_COMPLETED, Map.of()));

        RunEventBrokerSubscription subscription = broker.subscribe(
                RunEventSubscriptionCommand.builder()
                        .runId("run-1")
                        .afterSeq(0L)
                        .build(),
                event -> {
                });

        assertThat(subscription.isHistoryComplete()).isTrue();
        assertThat(subscription.getHistory()).extracting(RunEventResult::getSeq)
                .containsExactly(1L, 2L, 3L);
    }

    private RunEventResult result(
            Long seq,
            RunEventType type,
            Map<String, Object> data) {
        return RunEventResult.builder()
                .runId("run-1")
                .seq(seq)
                .type(type)
                .data(data)
                .build();
    }
}
