package com.lods.agent.infrastructure.model.run;

import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentRunEventCommand {
    private AgentRunEventRow row;
}
