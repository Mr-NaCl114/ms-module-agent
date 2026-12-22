package com.lods.agent.application.model.run;

import com.lods.agent.core.model.event.AgentEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppendRunEventCommand {
    private String runId;
    private AgentEventType type;
    private Map<String, Object> data;
}
