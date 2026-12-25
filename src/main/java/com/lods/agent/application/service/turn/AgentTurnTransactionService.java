package com.lods.agent.application.service.turn;

import com.lods.agent.application.assembler.ApplicationAssembler;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.application.support.AgentUrls;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.CreateAgentRunCommand;
import com.lods.agent.domain.model.session.ActivateAgentRunCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.AgentSessionQuery;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AssignAgentTurnRunCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.types.error.ProjectException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/**
 * 轮次接纳短事务，原子完成 Turn/Run 创建和会话活动槽占用。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnTransactionService {

    private final AgentSessionDomainService sessionDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentRunDomainService runDomainService;
    private final ApplicationAssembler assembler;
    private final Clock clock;

    @Transactional
    public TurnAcceptedResult accept(AcceptTurnCommand command) {
        AgentSession session = sessionDomainService.requireOwned(AgentSessionQuery.builder()
                .sessionId(command.getSessionId())
                .ownerUserId(command.getOwnerUserId())
                .build());
        if (ObjectUtils.isNotEmpty(session.getActiveRunId())) {
            throw ProjectException.of(AgentErrorCode.ACTIVE_RUN_EXISTS);
        }

        AgentTurn turn = turnDomainService.create(
                assembler.toCreateTurnCommand(command));
        AgentRun run = runDomainService.create(CreateAgentRunCommand.builder()
                .sessionId(command.getSessionId())
                .turnId(turn.getId())
                .build());
        turnDomainService.assignRun(AssignAgentTurnRunCommand.builder()
                .turnId(turn.getId())
                .runId(run.getId())
                .build());
        Instant now = clock.instant();
        sessionDomainService.activateRun(ActivateAgentRunCommand.builder()
                .sessionId(command.getSessionId())
                .ownerUserId(command.getOwnerUserId())
                .runId(run.getId())
                .occurredAt(now)
                .build());
        return TurnAcceptedResult.builder()
                .sessionId(command.getSessionId())
                .turnId(turn.getId())
                .runId(run.getId())
                .status(turn.getStatus())
                .eventsUrl(AgentUrls.eventsUrl(run.getId()))
                .dispatchRequired(true)
                .build();
    }
}
