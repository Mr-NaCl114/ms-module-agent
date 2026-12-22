package com.lods.agent.domain.model.turn;

import com.lods.agent.domain.model.turn.AgentTurn;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAgentTurnCommand {
    private AgentTurn turn;
}
