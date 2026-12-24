package com.lods.agent.domain.port;

import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AgentTurnIdempotencyQuery;
import com.lods.agent.domain.model.turn.AgentTurnStatusCommand;
import com.lods.agent.domain.model.turn.AssignAgentTurnRunCommand;

import java.util.Optional;

/**
 * 轮次持久化端口，由 infrastructure 实现。
 */
public interface AgentTurnRepository {

    AgentTurn insert(AgentTurn turn);

    Optional<AgentTurn> findById(String turnId);

    Optional<AgentTurn> findByIdempotency(AgentTurnIdempotencyQuery query);

    boolean assignRun(AssignAgentTurnRunCommand command);

    boolean updateStatus(AgentTurnStatusCommand command);
}
