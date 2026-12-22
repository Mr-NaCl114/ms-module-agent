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
public class FailRunRecordCommand {
    private String runId;
    private String from;
    private int version;
    private String code;
    private String message;
    private LocalDateTime now;
}
