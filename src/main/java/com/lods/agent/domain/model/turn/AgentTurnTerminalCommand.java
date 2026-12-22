package com.lods.agent.domain.model.turn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentTurnTerminalCommand {
    private String turnId;
    private String status;
    private String responseText;
    private Integer modelCalls;
    private Integer toolCalls;
    private String errorCode;
    private LocalDateTime finishedAt;
}
