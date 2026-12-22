package com.lods.agent.application.model.approval;

import com.lods.agent.domain.model.approval.ApprovalState;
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
public class ApprovalResult {
    private String id;
    private String runId;
    private String pausedSessionEventId;
    private List<String> toolCallKeys;
    private ApprovalState status;
    private Integer version;
    private LocalDateTime expiresAt;
}
