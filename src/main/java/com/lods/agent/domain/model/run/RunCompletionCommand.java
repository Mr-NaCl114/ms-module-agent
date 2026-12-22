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
public class RunCompletionCommand {
    private String runId;
    private String from;
    private int version;
    private String usageJson;
    private LocalDateTime now;
}
