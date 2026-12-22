package com.lods.agent.domain.model.run;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RunEventCursorQuery {
    private String runId;
    private long afterSeq;
}
