package com.lods.agent.domain.service.turn;

import com.lods.agent.domain.model.turn.AcceptAgentTurnCommand;
import com.lods.agent.domain.model.turn.AcceptedTurnResult;
import com.lods.agent.domain.model.turn.AgentTurnTerminalCommand;
import com.lods.agent.domain.model.turn.SaveAgentTurnCommand;
import com.lods.agent.domain.model.turn.TurnIdempotencyQuery;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.ReleaseActiveRunCommand;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.infrastructure.repo.AgentTurnRepository;
import com.lods.agent.infrastructure.model.turn.FindTurnByIdempotencyQuery;
import com.lods.agent.infrastructure.model.turn.PersistAgentTurnCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.model.run.SaveAgentRunCommand;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.model.session.AssignActiveRunCommand;
import com.lods.agent.domain.model.session.RequireOwnedSessionQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 轮次记录持久化和幂等查询。
 * 核心跳转：{@link com.lods.agent.application.service.turn.AgentTurnService} -> {@link AgentTurnDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnDomainService {
    private final AgentTurnRepository repository;
    private final AgentPersistenceAssembler assembler;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentRunDomainService runDomainService;

    public AcceptedTurnResult accept(AcceptAgentTurnCommand command) {
        AgentSession session = sessionDomainService.requireOwned(new RequireOwnedSessionQuery(
                command.getUserId(), command.getSessionId(), command.getNow()));
        AgentTurn existing = findByIdempotency(
                new TurnIdempotencyQuery(command.getSessionId(), command.getIdempotencyKey()));
        if (existing != null) {
            if (!command.getRequestHash().equals(existing.getRequestHash())) {
                throw new AgentException(AgentErrorCode.IDEMPOTENCY_CONTENT_CONFLICT);
            }
            AgentRun run = runDomainService.findByTurnId(existing.getId());
            return result(existing, run, false);
        }

        if (session.getActiveRunId() != null) {
            AgentRun active = runDomainService.findById(session.getActiveRunId());
            if (active == null || active.state().active()) {
                throw new AgentException(AgentErrorCode.RUN_IN_PROGRESS);
            }
            sessionDomainService.releaseActiveRun(
                    new ReleaseActiveRunCommand(
                            session.getId(), command.getNow()));
        }

        AgentTurn turn = new AgentTurn();
        turn.setId(command.getTurnId());
        turn.setSessionId(command.getSessionId());
        turn.setIdempotencyKey(command.getIdempotencyKey());
        turn.setRequestHash(command.getRequestHash());
        turn.setContent(command.getContent());
        turn.setStatus("ACCEPTED");
        turn.setDeadline(command.getDeadline());
        turn.setModelCalls(0);
        turn.setToolCalls(0);
        turn.setFinalRunId(command.getRunId());
        turn.setCreatedAt(command.getNow());
        turn.setVersion(0);
        save(new SaveAgentTurnCommand(turn));

        AgentRun run = new AgentRun();
        run.setId(command.getRunId());
        run.setTurnId(command.getTurnId());
        run.setSessionId(command.getSessionId());
        run.setStatus("ACCEPTED");
        run.setOwnerInstance(command.getOwnerInstance());
        run.setLeaseUntil(command.getNow().plus(command.getLeaseDuration()));
        run.setVersion(0);
        run.setLastEventSeq(0L);
        run.setCreatedAt(command.getNow());
        run.setUpdatedAt(command.getNow());
        runDomainService.save(new SaveAgentRunCommand(run));

        sessionDomainService.assignActiveRun(new AssignActiveRunCommand(
                command.getSessionId(), command.getRunId(), command.getNow()));
        return result(turn, run, true);
    }

    public AgentTurn findById(String id) {
        return assembler.toModel(repository.findById(id));
    }

    public AgentTurn findByIdempotency(TurnIdempotencyQuery query) {
        return assembler.toModel(repository.findByIdempotency(
                new FindTurnByIdempotencyQuery(
                        query.getSessionId(), query.getIdempotencyKey())));
    }

    public void save(SaveAgentTurnCommand command) {
        repository.save(new PersistAgentTurnCommand(
                assembler.toRow(command.getTurn())));
    }

    public AgentTurn finalize(AgentTurnTerminalCommand command) {
        AgentTurn turn = findById(command.getTurnId());
        if (turn == null) {
            throw new AgentException(AgentErrorCode.TURN_MISSING);
        }
        turn.setStatus(command.getStatus());
        turn.setResponseText(command.getResponseText());
        turn.setModelCalls(command.getModelCalls());
        turn.setToolCalls(command.getToolCalls());
        turn.setErrorCode(command.getErrorCode());
        turn.setFinishedAt(command.getFinishedAt());
        turn.setVersion(turn.getVersion() + 1);
        save(new SaveAgentTurnCommand(turn));
        return turn;
    }

    private AcceptedTurnResult result(AgentTurn turn, AgentRun run, boolean created) {
        return new AcceptedTurnResult(
                turn.getSessionId(), turn.getId(), run.getId(), run.state(), created);
    }
}
