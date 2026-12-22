package com.lods.agent.domain.model.run;

import com.lods.agent.domain.model.run.AgentRun;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAgentRunCommand {
    private AgentRun run;
}
