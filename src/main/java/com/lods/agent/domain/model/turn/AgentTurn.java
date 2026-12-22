package com.lods.agent.domain.model.turn;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentTurn {
    private String id;
    private String sessionId;
    private String idempotencyKey;
    private String requestHash;
    private String content;
    private String status;
    private LocalDateTime deadline;
    private Integer modelCalls;
    private Integer toolCalls;
    private String finalRunId;
    private String responseText;
    private String errorCode;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;
    private Integer version;
}
