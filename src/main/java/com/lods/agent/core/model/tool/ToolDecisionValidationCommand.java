package com.lods.agent.core.model.tool;

import com.lods.agent.core.model.model.AgentModelTurn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolDecisionValidationCommand {
    private AgentModelTurn turn;
    private List<ToolDecisionCommand> decisions;
}
