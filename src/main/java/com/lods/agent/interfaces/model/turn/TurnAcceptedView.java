package com.lods.agent.interfaces.model.turn;

import com.lods.agent.domain.model.run.RunState;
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
public class TurnAcceptedView {
    private String sessionId;
    private String turnId;
    private String runId;
    private RunState status;
    private String eventsUrl;
}
