package com.lods.agent.application.model.run;

import com.lods.agent.domain.model.run.RunState;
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
public class RunResult {
    private String id;
    private String sessionId;
    private String turnId;
    private RunState status;
    private Integer version;
    private Long lastEventSeq;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime leaseUntil;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
}
