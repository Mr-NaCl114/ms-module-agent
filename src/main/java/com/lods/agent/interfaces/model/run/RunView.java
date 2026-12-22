package com.lods.agent.interfaces.model.run;

import com.lods.agent.domain.model.run.RunState;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunView {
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
