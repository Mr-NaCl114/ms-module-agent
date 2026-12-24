package com.lods.agent.infrastructure.repo;

import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AgentTurnIdempotencyQuery;
import com.lods.agent.domain.model.turn.AgentTurnStatusCommand;
import com.lods.agent.domain.model.turn.AssignAgentTurnRunCommand;
import com.lods.agent.domain.port.AgentTurnRepository;
import com.lods.agent.infrastructure.assembler.PersistenceAssembler;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import com.lods.agent.infrastructure.repo.mapper.AgentTurnMapper;
import com.lods.agent.model.turn.TurnStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * 轮次仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class AgentTurnRepositoryImpl implements AgentTurnRepository {

    private final AgentTurnMapper mapper;
    private final PersistenceAssembler assembler;

    @Override
    public AgentTurn insert(AgentTurn turn) {
        AgentTurnRow row = assembler.toRow(turn);
        mapper.insert(row);
        return turn;
    }

    @Override
    public Optional<AgentTurn> findById(String turnId) {
        return Optional.ofNullable(mapper.selectById(turnId))
                .map(assembler::toDomain);
    }

    @Override
    public Optional<AgentTurn> findByIdempotency(AgentTurnIdempotencyQuery query) {
        return Optional.ofNullable(mapper.findByIdempotency(
                        query.getSessionId(),
                        query.getIdempotencyKey()))
                .map(assembler::toDomain);
    }

    @Override
    public boolean assignRun(AssignAgentTurnRunCommand command) {
        return mapper.assignRun(command.getTurnId(), command.getRunId()) == 1;
    }

    @Override
    public boolean updateStatus(AgentTurnStatusCommand command) {
        Instant finishedAt = command.getStatus() == TurnStatus.COMPLETED
                || command.getStatus() == TurnStatus.FAILED
                ? Instant.now()
                : null;
        return mapper.updateStatus(
                command.getTurnId(),
                command.getStatus().name(),
                command.getResponseText(),
                command.getErrorCode(),
                finishedAt) == 1;
    }
}
