package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 追加运行事件的应用命令。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppendRunEventCommand {
    private String runId;
    private Long seq;
    private RunEventType type;
    private RunEventPayload payload;
    private Instant occurredAt;
}
