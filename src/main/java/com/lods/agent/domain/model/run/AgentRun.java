package com.lods.agent.domain.model.run;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentRun {
    private String id;
    private String turnId;
    private String sessionId;
    private String status;
    private String ownerInstance;
    private LocalDateTime leaseUntil;
    private Integer version;
    private Long lastEventSeq;
    private String configSnapshotJson;
    private String usageJson;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RunState state() {
        return RunState.valueOf(status);
    }
}
