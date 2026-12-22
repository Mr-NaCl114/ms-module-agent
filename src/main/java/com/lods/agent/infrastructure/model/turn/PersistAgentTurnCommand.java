package com.lods.agent.infrastructure.model.turn;

import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersistAgentTurnCommand {
    private AgentTurnRow row;
}
