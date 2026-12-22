package com.lods.agent.infrastructure.model.run;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransitionRunRecordCommand {
    private String runId;
    private String from;
    private String to;
    private int version;
    private String owner;
    private LocalDateTime leaseUntil;
    private LocalDateTime now;
}
