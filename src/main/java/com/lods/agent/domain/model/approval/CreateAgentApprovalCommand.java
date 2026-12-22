package com.lods.agent.domain.model.approval;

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
public class CreateAgentApprovalCommand {
    private String runId;
    private String pausedSessionEventId;
    private String toolCallKeysJson;
    private LocalDateTime expiresAt;
    private LocalDateTime now;
}
