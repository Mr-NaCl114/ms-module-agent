package com.lods.agent.application.model.run;

import com.lods.agent.core.model.event.AgentEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunEventResult {
    private String eventId;
    private Long seq;
    private String sessionId;
    private String turnId;
    private String runId;
    private AgentEventType type;
    private Integer schemaVersion;
    private Instant occurredAt;
    private Map<String, Object> data;
}
