package com.lods.agent.domain.model.run;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentRunEvent {
    private Long id;
    private String eventId;
    private String runId;
    private Long seq;
    private String type;
    private String payloadJson;
    private LocalDateTime createdAt;
}
