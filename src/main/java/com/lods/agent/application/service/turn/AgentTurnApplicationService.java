package com.lods.agent.application.service.turn;

import com.lods.agent.application.assembler.ApplicationAssembler;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.application.port.AgentRunDispatcherPort;
import com.lods.agent.application.support.AgentUrls;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.CreateAgentRunCommand;
import com.lods.agent.domain.model.session.ActivateAgentRunCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.AgentSessionQuery;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AgentTurnIdempotencyQuery;
import com.lods.agent.domain.model.turn.AssignAgentTurnRunCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 轮次接纳用例，在一个数据库事务中完成幂等校验、Turn/Run 创建和会话槽占用。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnApplicationService {

    private final AgentSessionDomainService sessionDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentRunDomainService runDomainService;
    private final AgentRunDispatcherPort dispatcherPort;
    private final ApplicationAssembler assembler;
    private final PlatformTransactionManager transactionManager;

    public TurnAcceptedResult accept(AcceptTurnCommand command) {
        String requestHash = hash(command.getContent());
        AtomicBoolean created = new AtomicBoolean(false);
        TurnAcceptedResult result = new TransactionTemplate(transactionManager).execute(status ->
                acceptInTransaction(command, requestHash, created));
        if (result == null) {
            throw new AgentException(AgentErrorCode.INTERNAL_ERROR);
        }
        if (created.get()) {
            dispatcherPort.dispatch(result.getRunId());
        }
        return result;
    }

    private TurnAcceptedResult acceptInTransaction(
            AcceptTurnCommand command, String requestHash, AtomicBoolean created) {
        AgentSession session = sessionDomainService.requireOwned(AgentSessionQuery.builder()
                .sessionId(command.getSessionId())
                .ownerUserId(command.getOwnerUserId())
                .build());
        AgentTurn existing = turnDomainService.findByIdempotency(AgentTurnIdempotencyQuery.builder()
                        .sessionId(command.getSessionId())
                        .idempotencyKey(command.getIdempotencyKey())
                        .build())
                .orElse(null);
        if (existing != null) {
            if (!existing.getRequestHash().equals(requestHash)) {
                throw new AgentException(AgentErrorCode.IDEMPOTENCY_CONFLICT);
            }
            AgentRun existingRun = runDomainService.requireById(existing.getRunId());
            if (existingRun.getState() == com.lods.agent.model.run.RunState.ACCEPTED) {
                created.set(true);
            }
            return toAcceptedResult(existing);
        }
        if (session.getActiveRunId() != null) {
            throw new AgentException(AgentErrorCode.ACTIVE_RUN_EXISTS);
        }

        AgentTurn turn = turnDomainService.create(assembler.toCreateTurnCommand(command)
                .toBuilder()
                .requestHash(requestHash)
                .build());
        AgentRun run = runDomainService.create(CreateAgentRunCommand.builder()
                .sessionId(command.getSessionId())
                .turnId(turn.getId())
                .build());
        turnDomainService.assignRun(AssignAgentTurnRunCommand.builder()
                .turnId(turn.getId())
                .runId(run.getId())
                .build());
        sessionDomainService.activateRun(ActivateAgentRunCommand.builder()
                .sessionId(command.getSessionId())
                .ownerUserId(command.getOwnerUserId())
                .runId(run.getId())
                .build());
        created.set(true);
        return TurnAcceptedResult.builder()
                .sessionId(command.getSessionId())
                .turnId(turn.getId())
                .runId(run.getId())
                .status(turn.getStatus())
                .eventsUrl(AgentUrls.eventsUrl(run.getId()))
                .build();
    }

    private TurnAcceptedResult toAcceptedResult(AgentTurn turn) {
        return TurnAcceptedResult.builder()
                .sessionId(turn.getSessionId())
                .turnId(turn.getId())
                .runId(turn.getRunId())
                .status(turn.getStatus())
                .eventsUrl(AgentUrls.eventsUrl(turn.getRunId()))
                .build();
    }

    private String hash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(content.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 不可用", exception);
        }
    }
}
