package com.lods.agent.infrastructure.model.run;

import com.lods.agent.infrastructure.model.run.AgentRunRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentRunCommand {
    private AgentRunRow row;
}
