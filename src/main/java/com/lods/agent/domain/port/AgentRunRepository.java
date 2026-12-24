package com.lods.agent.domain.port;

import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunClaimCommand;
import com.lods.agent.domain.model.run.AgentRunTransitionCommand;

import java.util.Optional;

/**
 * 运行聚合持久化端口，由 infrastructure 实现。
 */
public interface AgentRunRepository {

    AgentRun insert(AgentRun run);

    Optional<AgentRun> findById(String runId);

    boolean claimAccepted(AgentRunClaimCommand command);

    boolean transition(AgentRunTransitionCommand command);
}
