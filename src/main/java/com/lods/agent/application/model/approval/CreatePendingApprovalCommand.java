package com.lods.agent.application.model.approval;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePendingApprovalCommand {
    private String runId;
    private String turnId;
    private LocalDateTime turnDeadline;
    private String pausedSessionEventId;
    private List<String> awaitingToolCallKeys;
}
