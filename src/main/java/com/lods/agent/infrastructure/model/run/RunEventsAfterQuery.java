package com.lods.agent.infrastructure.model.run;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RunEventsAfterQuery {
    private String runId;
    private long afterSeq;
}
