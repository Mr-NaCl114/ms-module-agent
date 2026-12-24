package com.lods.agent.domain.service.turn;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.turn.*;
import com.lods.agent.domain.port.AgentTurnRepository;
import com.lods.agent.model.turn.TurnStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * 轮次原子领域规则，负责创建幂等轮次和推进状态。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnDomainService {

    private final AgentTurnRepository turnRepository;

    public AgentTurn create(CreateAgentTurnCommand command) {
        AgentTurn turn = AgentTurn.builder()
                .id(UUID.randomUUID().toString())
                .sessionId(command.getSessionId())
                .idempotencyKey(command.getIdempotencyKey())
                .requestHash(command.getRequestHash())
                .content(command.getContent())
                .status(TurnStatus.ACCEPTED)
                .version(0)
                .createdAt(Instant.now())
                .build();
        return turnRepository.insert(turn);
    }

    public Optional<AgentTurn> findByIdempotency(AgentTurnIdempotencyQuery query) {
        return turnRepository.findByIdempotency(query);
    }

    public Optional<AgentTurn> findById(String turnId) {
        return turnRepository.findById(turnId);
    }

    public void assignRun(AssignAgentTurnRunCommand command) {
        if (!turnRepository.assignRun(command)) {
            throw new AgentException(AgentErrorCode.RUN_STATE_INVALID);
        }
    }

    public void updateStatus(AgentTurnStatusCommand command) {
        if (!turnRepository.updateStatus(command)) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
    }
}
