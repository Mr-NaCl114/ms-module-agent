package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.application.model.run.CompleteAgentRunCommand;
import com.lods.agent.application.model.run.FailAgentRunCommand;

import com.lods.agent.application.support.AgentJsonCodec;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.run.RunState;
import com.lods.agent.domain.model.turn.TurnState;
import com.lods.agent.domain.service.approval.AgentApprovalDomainService;
import com.lods.agent.domain.model.approval.CancelPendingApprovalCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.model.run.RunCompletionCommand;
import com.lods.agent.domain.model.run.RunFailureCommand;
import com.lods.agent.domain.model.run.RunInterruptCommand;
import com.lods.agent.domain.model.run.RunTransitionCommand;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.model.session.ReleaseActiveRunCommand;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.domain.model.turn.AgentTurnTerminalCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 任务完成、失败、取消和租约中断的终态写入。
 * 核心跳转：{@link AgentExecutionOrchestrator}/{@link AgentMaintenanceService} -> {@link AgentRunFinalizationService}。
 */
@Service
@RequiredArgsConstructor
public class AgentRunFinalizationService {

    private final AgentRunDomainService runDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentApprovalDomainService approvalDomainService;
    private final AgentRunEventService eventService;
    private final AgentJsonCodec jsonCodec;
    private final Clock clock;

    @Transactional
    public void complete(CompleteAgentRunCommand command) {
        String runId = command.getRunId();
        AgentRun run = runDomainService.findForUpdate(runId);
        if (run == null || run.state().terminal() || run.state() == RunState.WAITING_USER) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        int changed = runDomainService.complete(new RunCompletionCommand(
                runId, run.getStatus(), run.getVersion(),
                jsonCodec.write(command.getOutcome().getUsage(), AgentErrorCode.INTERNAL_ERROR), now));
        if (changed != 1) {
            throw new AgentException(AgentErrorCode.RUN_STATE_CHANGED);
        }

        AgentTurn turn = turnDomainService.findById(run.getTurnId());
        turnDomainService.finalize(new AgentTurnTerminalCommand(
                turn.getId(), TurnState.COMPLETED.name(), command.getOutcome().getFinalText(),
                command.getModelCalls(), command.getToolCalls(), null, now));
        releaseSession(run.getSessionId(), now);
        eventService.append(new AppendRunEventCommand(runId, AgentEventType.RUN_COMPLETED, Map.of(
                "finishReason", command.getOutcome().getFinishReason() == null
                        ? "" : command.getOutcome().getFinishReason().name())));
    }

    @Transactional
    public void fail(FailAgentRunCommand command) {
        String runId = command.getRunId();
        AgentErrorCode errorCode = command.getErrorCode();
        AgentRun run = runDomainService.findForUpdate(runId);
        if (run == null || run.state().terminal()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        int changed = runDomainService.fail(new RunFailureCommand(
                runId, run.getStatus(), run.getVersion(),
                errorCode.code(), errorCode.message(), now));
        if (changed != 1) {
            return;
        }

        AgentTurn turn = turnDomainService.findById(run.getTurnId());
        turnDomainService.finalize(new AgentTurnTerminalCommand(
                turn.getId(), TurnState.FAILED.name(), null,
                command.getModelCalls(), command.getToolCalls(), errorCode.code(), now));
        releaseSession(run.getSessionId(), now);
        eventService.append(new AppendRunEventCommand(runId, AgentEventType.RUN_FAILED, Map.of(
                "code", errorCode.code(),
                "message", errorCode.message(),
                "kind", command.getKind() == null
                        ? AgentExecutionKind.FAILED.name() : command.getKind().name())));
    }

    @Transactional
    public void cancel(String runId) {
        AgentRun run = runDomainService.findForUpdate(runId);
        if (run == null || run.state().terminal()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        int changed = runDomainService.transition(new RunTransitionCommand(
                runId, run.getStatus(), RunState.CANCELLED.name(), run.getVersion(),
                "cancel", null, now));
        if (changed != 1) {
            return;
        }
        AgentTurn turn = turnDomainService.findById(run.getTurnId());
        turnDomainService.finalize(new AgentTurnTerminalCommand(
                turn.getId(), TurnState.CANCELLED.name(), null,
                turn.getModelCalls(), turn.getToolCalls(), AgentErrorCode.RUN_CANCELLED.code(), now));
        approvalDomainService.cancelPending(new CancelPendingApprovalCommand(runId, now));
        releaseSession(run.getSessionId(), now);
        eventService.append(new AppendRunEventCommand(
                runId, AgentEventType.RUN_CANCELLED, Map.of()));
    }

    @Transactional
    public void interrupt(String runId) {
        LocalDateTime now = LocalDateTime.now(clock);
        int changed = runDomainService.interruptExpired(
                new RunInterruptCommand(runId, "lease-reaper", now));
        if (changed != 1) {
            return;
        }
        AgentRun run = runDomainService.findById(runId);
        AgentTurn turn = turnDomainService.findById(run.getTurnId());
        turnDomainService.finalize(new AgentTurnTerminalCommand(
                turn.getId(), TurnState.INTERRUPTED.name(), null,
                turn.getModelCalls(), turn.getToolCalls(), AgentErrorCode.LEASE_EXPIRED.code(), now));
        releaseSession(run.getSessionId(), now);
        eventService.append(new AppendRunEventCommand(runId, AgentEventType.RUN_INTERRUPTED, Map.of(
                "code", AgentErrorCode.LEASE_EXPIRED.code(),
                "message", AgentErrorCode.LEASE_EXPIRED.message())));
    }

    private void releaseSession(String sessionId, LocalDateTime now) {
        sessionDomainService.releaseActiveRun(new ReleaseActiveRunCommand(sessionId, now));
    }

}
