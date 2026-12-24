package com.lods.agent.infrastructure.repo;

import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunClaimCommand;
import com.lods.agent.domain.model.run.AgentRunTransitionCommand;
import com.lods.agent.domain.port.AgentRunRepository;
import com.lods.agent.infrastructure.assembler.PersistenceAssembler;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import com.lods.agent.infrastructure.repo.mapper.AgentRunMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * 运行聚合仓储实现，所有状态变更都以 SQL 条件更新获得并发保护。
 */
@Repository
@RequiredArgsConstructor
public class AgentRunRepositoryImpl implements AgentRunRepository {

    private final AgentRunMapper mapper;
    private final PersistenceAssembler assembler;

    @Override
    public AgentRun insert(AgentRun run) {
        AgentRunRow row = assembler.toRow(run);
        mapper.insert(row);
        return run;
    }

    @Override
    public Optional<AgentRun> findById(String runId) {
        return Optional.ofNullable(mapper.selectById(runId))
                .map(assembler::toDomain);
    }

    @Override
    public boolean claimAccepted(AgentRunClaimCommand command) {
        Instant now = Instant.now();
        return mapper.claimAccepted(
                command.getRunId(),
                command.getOwnerInstance(),
                command.getLeaseUntil(),
                now) == 1;
    }

    @Override
    public boolean transition(AgentRunTransitionCommand command) {
        return mapper.transition(
                command.getRunId(),
                command.getExpectedState().name(),
                command.getTargetState().name(),
                command.getErrorCode(),
                command.getErrorMessage(),
                Instant.now()) == 1;
    }
}
