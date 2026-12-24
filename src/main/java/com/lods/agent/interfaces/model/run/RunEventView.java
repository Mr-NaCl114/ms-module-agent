package com.lods.agent.interfaces.model.run;

import lombok.*;

import java.time.Instant;
import java.util.Map;

/**
 * SSE 事件统一包络，客户端按 seq 去重并可断线重放。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class RunEventView {
    private Integer schemaVersion;
    private String eventId;
    private String runId;
    private Long seq;
    private String type;
    private Instant occurredAt;
    private Map<String, Object> data;
}
