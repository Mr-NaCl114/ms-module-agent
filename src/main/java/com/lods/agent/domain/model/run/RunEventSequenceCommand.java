package com.lods.agent.domain.model.run;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RunEventSequenceCommand {
    private String runId;
    private long expected;
    private long next;
    private LocalDateTime now;
}
