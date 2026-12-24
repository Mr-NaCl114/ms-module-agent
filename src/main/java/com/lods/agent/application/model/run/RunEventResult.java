package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunEventType;
import lombok.*;

import java.time.Instant;
import java.util.Map;

/**
 * 可回放和投影的运行事件结果。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventResult {
    private String eventId;
    private String runId;
    private Long seq;
    private RunEventType type;
    private Map<String, Object> data;
    private Instant occurredAt;
}
