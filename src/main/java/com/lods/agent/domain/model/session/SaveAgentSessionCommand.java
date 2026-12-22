package com.lods.agent.domain.model.session;

import com.lods.agent.domain.model.session.AgentSession;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAgentSessionCommand {
    private AgentSession session;
}
