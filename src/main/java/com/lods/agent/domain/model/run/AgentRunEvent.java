package com.lods.agent.domain.model.run;

import com.lods.agent.model.run.RunEventType;
import lombok.*;

import java.time.Instant;

/**
 * 运行过程事件，按 runId 内单调序号持久化。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentRunEvent {
    private String eventId;
    private String runId;
    private Long seq;
    private RunEventType type;
    private String payload;
    private Instant occurredAt;
}
