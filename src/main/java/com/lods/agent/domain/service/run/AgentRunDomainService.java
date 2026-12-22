package com.lods.agent.domain.service.run;

import com.lods.agent.domain.model.run.RunCompletionCommand;
import com.lods.agent.domain.model.run.RunEventSequenceCommand;
import com.lods.agent.domain.model.run.RunFailureCommand;
import com.lods.agent.domain.model.run.RunHeartbeatCommand;
import com.lods.agent.domain.model.run.RunInterruptCommand;
import com.lods.agent.domain.model.run.RunOwnershipQuery;
import com.lods.agent.domain.model.run.RunTransitionCommand;
import com.lods.agent.domain.model.run.SaveAgentRunCommand;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.model.session.RequireOwnedSessionQuery;
import com.lods.agent.infrastructure.model.run.AdvanceRunEventSeqCommand;
import com.lods.agent.infrastructure.model.run.CompleteRunRecordCommand;
import com.lods.agent.infrastructure.model.run.FailRunRecordCommand;
import com.lods.agent.infrastructure.model.run.HeartbeatRunRecordCommand;
import com.lods.agent.infrastructure.model.run.InterruptRunRecordCommand;
import com.lods.agent.infrastructure.model.run.PersistAgentRunCommand;
import com.lods.agent.infrastructure.model.run.TransitionRunRecordCommand;
import com.lods.agent.infrastructure.repo.AgentRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务状态、事件序号、租约和过期查询持久化。
 * 核心跳转：任务应用服务 -> {@link AgentRunDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class AgentRunDomainService {
    private final AgentRunRepository repository;
    private final AgentPersistenceAssembler assembler;
    private final AgentSessionDomainService sessionDomainService;

    public AgentRun findById(String id) {
        return assembler.toModel(repository.findById(id));
    }

    public AgentRun findForUpdate(String id) {
        return assembler.toModel(repository.findForUpdate(id));
    }

    public AgentRun findByTurnId(String turnId) {
        return assembler.toModel(repository.findByTurnId(turnId));
    }

    public AgentRun requireOwned(RunOwnershipQuery query) {
        AgentRun run = findById(query.getRunId());
        if (run == null) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        AgentSession session = sessionDomainService.requireOwned(new RequireOwnedSessionQuery(
                query.getUserId(), run.getSessionId(), query.getNow()));
        if (!run.getSessionId().equals(session.getId())) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        return run;
    }

    public void save(SaveAgentRunCommand command) {
        repository.save(new PersistAgentRunCommand(
                assembler.toRow(command.getRun())));
    }

    public int transition(RunTransitionCommand command) {
        return repository.transition(new TransitionRunRecordCommand(
                command.getRunId(), command.getFrom(), command.getTo(), command.getVersion(),
                command.getOwner(), command.getLeaseUntil(), command.getNow()));
    }

    public int advanceEventSeq(RunEventSequenceCommand command) {
        return repository.advanceEventSeq(new AdvanceRunEventSeqCommand(
                command.getRunId(), command.getExpected(), command.getNext(), command.getNow()));
    }

    public int heartbeat(RunHeartbeatCommand command) {
        return repository.heartbeat(new HeartbeatRunRecordCommand(
                command.getOwner(), command.getLeaseUntil(), command.getNow()));
    }

    public List<String> expiredRunIds(LocalDateTime now) {
        return repository.expiredRunIds(now);
    }

    public int complete(RunCompletionCommand command) {
        return repository.complete(new CompleteRunRecordCommand(
                command.getRunId(), command.getFrom(), command.getVersion(),
                command.getUsageJson(), command.getNow()));
    }

    public int fail(RunFailureCommand command) {
        return repository.fail(new FailRunRecordCommand(
                command.getRunId(), command.getFrom(), command.getVersion(),
                command.getCode(), command.getMessage(), command.getNow()));
    }

    public int interruptExpired(RunInterruptCommand command) {
        return repository.interruptExpired(new InterruptRunRecordCommand(
                command.getRunId(), command.getOwner(), command.getNow()));
    }
}
