package com.lods.agent.application.model.run;

import com.lods.agent.model.run.RunEventType;
import lombok.*;

/**
 * 追加运行事件的应用命令。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AppendRunEventCommand {
    private String runId;
    private RunEventType type;
    private RunEventPayload payload;
}
