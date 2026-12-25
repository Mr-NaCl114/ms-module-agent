package com.lods.agent.domain.service.turn;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AgentTurnStatusCommand;
import com.lods.agent.domain.model.turn.AssignAgentTurnRunCommand;
import com.lods.agent.domain.model.turn.CreateAgentTurnCommand;
import com.lods.agent.domain.port.AgentTurnRepository;
import com.lods.agent.model.turn.TurnStatus;
import com.lods.types.error.ProjectException;
import com.lods.util.SnowflakeId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Optional;

/**
 * 轮次原子领域规则，负责创建轮次和推进状态。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnDomainService {

    private final AgentTurnRepository turnRepository;
    private final Clock clock;

    public AgentTurn create(CreateAgentTurnCommand command) {
        AgentTurn turn = AgentTurn.builder()
                .id(SnowflakeId.nextId())
                .sessionId(command.getSessionId())
                .content(command.getContent())
                .status(TurnStatus.ACCEPTED)
                .version(0)
                .createdAt(clock.instant())
                .build();
        return turnRepository.insert(turn);
    }

    public Optional<AgentTurn> findById(String turnId) {
        return turnRepository.findById(turnId);
    }

    public void assignRun(AssignAgentTurnRunCommand command) {
        if (!turnRepository.assignRun(command)) {
            throw ProjectException.of(AgentErrorCode.RUN_STATE_INVALID);
        }
    }

    public void updateStatus(AgentTurnStatusCommand command) {
        if (!turnRepository.updateStatus(command)) {
            throw ProjectException.of(AgentErrorCode.RUN_NOT_FOUND);
        }
    }
}
