package com.lods.agent.infrastructure.model.session;

import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentSessionCommand {
    private AgentSessionRow row;
}
