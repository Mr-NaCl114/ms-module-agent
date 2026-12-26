package com.lods.agent.domain.model.run;

import com.lods.agent.model.run.RunEventType;
import lombok.*;

import java.time.Instant;

/**
 * 追加运行事件的领域命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AppendAgentRunEventCommand {
    private String runId;
    private Long seq;
    private RunEventType type;
    private String payload;
    private Instant occurredAt;
}
