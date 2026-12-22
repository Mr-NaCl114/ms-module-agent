package com.lods.agent.application.service.approval;

import com.lods.agent.application.model.approval.ApprovalResult;
import com.lods.agent.application.model.approval.CreatePendingApprovalCommand;
import com.lods.agent.application.model.approval.GetApprovalQuery;
import com.lods.agent.application.model.approval.ResolveApprovalCommand;
import com.lods.agent.application.model.approval.ResumeAcceptanceResult;

import com.fasterxml.jackson.core.type.TypeReference;
import com.lods.agent.application.support.AgentInputSupport;
import com.lods.agent.application.support.AgentJsonCodec;
import com.lods.agent.application.assembler.ApprovalAssembler;
import com.lods.agent.application.port.AgentRuntimePort;
import com.lods.agent.application.model.runtime.AgentRuntimeSettings;
import com.lods.agent.core.model.event.AgentEventType;
import com.lods.agent.application.assembler.RunAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.approval.AgentApproval;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.approval.ApprovalState;
import com.lods.agent.domain.model.run.RunState;
import com.lods.agent.domain.model.turn.TurnState;
import com.lods.agent.application.service.run.AgentRunEventService;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.domain.service.approval.AgentApprovalDomainService;
import com.lods.agent.domain.model.approval.ApprovalDecisionKeysCommand;
import com.lods.agent.domain.model.approval.CreateAgentApprovalCommand;
import com.lods.agent.domain.model.approval.ExpireAgentApprovalCommand;
import com.lods.agent.domain.model.approval.ResolveAgentApprovalCommand;
import com.lods.agent.domain.model.approval.SaveAgentApprovalCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.model.run.RunTransitionCommand;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.model.session.SaveAgentSessionCommand;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.domain.model.turn.SaveAgentTurnCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 工具审批创建、查询、决策恢复和过期终结。
 * 核心跳转：Run/Approval Controller -> {@link ApprovalService} -> Approval/Run/Turn 领域服务。
 */
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final AgentApprovalDomainService approvalDomainService;
    private final AgentRunDomainService runDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentRunEventService eventService;
    private final RunAssembler runAssembler;
    private final ApprovalAssembler approvalAssembler;
    private final AgentRuntimePort runtimePort;
    private final AgentJsonCodec jsonCodec;
    private final Clock clock;

    @Transactional
    public RunResult createPending(CreatePendingApprovalCommand command) {
        AgentRun run = runDomainService.findById(command.getRunId());
        AgentTurn turn = turnDomainService.findById(command.getTurnId());
        AgentRun locked = runDomainService.findForUpdate(command.getRunId());
        if (locked == null || locked.state() != RunState.RUNNING_TOOLS) {
            throw new AgentException(AgentErrorCode.RUN_NOT_WAITABLE);
        }
        AgentRuntimeSettings settings = runtimePort.settings();
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime approvalDeadline = now.plus(settings.getApprovalTtl());
        LocalDateTime expiresAt = command.getTurnDeadline().isBefore(approvalDeadline)
                ? command.getTurnDeadline() : approvalDeadline;
        AgentApproval approval = approvalDomainService.createPending(
                new CreateAgentApprovalCommand(
                        locked.getId(), command.getPausedSessionEventId(),
                        writeJson(command.getAwaitingToolCallKeys()), expiresAt, now));

        int changed = runDomainService.transition(new RunTransitionCommand(
                locked.getId(), RunState.RUNNING_TOOLS.name(), RunState.WAITING_USER.name(),
                locked.getVersion(), runtimePort.instanceId(), null, now));
        if (changed != 1) {
            throw new AgentException(AgentErrorCode.RUN_STATE_CHANGED);
        }
        turn.setStatus(TurnState.WAITING_USER.name());
        turn.setVersion(turn.getVersion() + 1);
        turnDomainService.save(new SaveAgentTurnCommand(turn));

        eventService.append(new AppendRunEventCommand(locked.getId(), AgentEventType.APPROVAL_REQUIRED, Map.of(
                "approvalId", approval.getId(),
                "approvalVersion", approval.getVersion(),
                "toolCallKeys", command.getAwaitingToolCallKeys(),
                "expiresAt", expiresAt.toString())));
        eventService.append(new AppendRunEventCommand(locked.getId(), AgentEventType.RUN_WAITING_USER, Map.of(
                "approvalId", approval.getId())));
        return runAssembler.toResult(runDomainService.findById(locked.getId()));
    }

    public ApprovalResult getPending(GetApprovalQuery query) {
        AgentRun run = requireOwnedRun(query.getUserId(), query.getRunId());
        ApprovalResult approval = findPending(run.getId());
        if (approval == null) {
            throw new AgentException(AgentErrorCode.APPROVAL_NOT_FOUND);
        }
        return approval;
    }

    public ApprovalResult findPending(String runId) {
        AgentApproval approval = approvalDomainService.findByRun(runId);
        if (approval == null
                || !ApprovalState.PENDING.name().equals(approval.getStatus())
                || !approval.getExpiresAt().isAfter(LocalDateTime.now(clock))) {
            return null;
        }
        return toResult(approval);
    }

    @Transactional
    public ResumeAcceptanceResult resolve(ResolveApprovalCommand command) {
        AgentInputSupport.requireIdempotencyKey(command.getIdempotencyKey());
        Long userId = command.getUserId();
        String runId = command.getRunId();
        String idempotencyKey = command.getIdempotencyKey();
        AgentRun sessionOwner = runDomainService.findById(runId);
        AgentSession session = sessionDomainService.findForUpdate(
                sessionOwner == null ? "" : sessionOwner.getSessionId());
        if (session == null || !userId.equals(session.getOwnerUserId())) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        AgentRun run = runDomainService.findForUpdate(runId);
        if (run == null || !session.getId().equals(run.getSessionId())) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        AgentApproval approval = approvalDomainService.findByRunForUpdate(runId);
        if (approval == null) {
            throw new AgentException(AgentErrorCode.APPROVAL_NOT_FOUND);
        }

        String decisionHash = hash(command.getDecisions());
        if (ApprovalState.RESOLVED.name().equals(approval.getStatus())) {
            if (idempotencyKey.equals(approval.getIdempotencyKey())
                    && decisionHash.equals(approval.getDecisionHash())) {
                return new ResumeAcceptanceResult(
                        runAssembler.toResult(run),
                        command.getDecisions(),
                        command.getProviderCredential(),
                        idempotencyKey, null, false);
            }
            throw new AgentException(AgentErrorCode.APPROVAL_ALREADY_RESOLVED);
        }
        if (!ApprovalState.PENDING.name().equals(approval.getStatus())
                || approval.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
            expire(approval, run, session);
            return new ResumeAcceptanceResult(
                    runAssembler.toResult(run), List.of(), command.getProviderCredential(),
                    idempotencyKey, null, false);
        }
        if (!Integer.valueOf(approval.getVersion()).equals(command.getApprovalVersion())) {
            throw new AgentException(AgentErrorCode.APPROVAL_VERSION_CONFLICT);
        }

        List<String> pendingKeys = readKeys(approval.getToolCallKeysJson());
        approvalDomainService.validateDecisionKeys(new ApprovalDecisionKeysCommand(
                pendingKeys, command.getDecisions().stream()
                        .map(item -> item.getToolCallKey()).toList()));

        LocalDateTime now = LocalDateTime.now(clock);
        approval = approvalDomainService.resolve(new ResolveAgentApprovalCommand(
                runId, command.getApprovalVersion(), idempotencyKey,
                decisionHash, writeJson(command.getDecisions()), userId, now));

        int changed = runDomainService.transition(new RunTransitionCommand(
                run.getId(), RunState.WAITING_USER.name(), RunState.RUNNING_TOOLS.name(),
                run.getVersion(), runtimePort.instanceId(),
                now.plus(runtimePort.settings().getLeaseDuration()), now));
        if (changed != 1) {
            throw new AgentException(AgentErrorCode.RUN_STATE_CHANGED);
        }
        AgentTurn turn = turnDomainService.findById(run.getTurnId());
        turn.setStatus(TurnState.RUNNING.name());
        turn.setVersion(turn.getVersion() + 1);
        turnDomainService.save(new SaveAgentTurnCommand(turn));

        eventService.append(new AppendRunEventCommand(runId, AgentEventType.APPROVAL_RESOLVED, Map.of(
                "approvalId", approval.getId(),
                "approvalVersion", approval.getVersion())));
        eventService.append(new AppendRunEventCommand(
                runId, AgentEventType.RUN_RESUMED, Map.of()));
        return new ResumeAcceptanceResult(
                runAssembler.toResult(runDomainService.findById(runId)),
                command.getDecisions(),
                command.getProviderCredential(),
                idempotencyKey,
                approval.getPausedSessionEventId(),
                true);
    }

    @Transactional
    public void expireApproval(String approvalId) {
        AgentApproval candidate = approvalDomainService.findById(approvalId);
        if (candidate == null || !ApprovalState.PENDING.name().equals(candidate.getStatus())) {
            return;
        }
        AgentRun candidateRun = runDomainService.findById(candidate.getRunId());
        if (candidateRun == null) {
            return;
        }
        AgentSession session = sessionDomainService.findForUpdate(candidateRun.getSessionId());
        AgentRun run = runDomainService.findForUpdate(candidateRun.getId());
        AgentApproval approval = approvalDomainService.findByIdForUpdate(approvalId);
        if (session == null || run == null || approval == null
                || !ApprovalState.PENDING.name().equals(approval.getStatus())
                || approval.getExpiresAt().isAfter(LocalDateTime.now(clock))) {
            return;
        }
        expire(approval, run, session);
    }

    private void expire(AgentApproval approval, AgentRun run, AgentSession session) {
        LocalDateTime now = LocalDateTime.now(clock);
        approvalDomainService.expire(new ExpireAgentApprovalCommand(run.getId(), now));
        if (run.state() == RunState.WAITING_USER) {
            runDomainService.transition(new RunTransitionCommand(
                    run.getId(), RunState.WAITING_USER.name(), RunState.FAILED.name(),
                    run.getVersion(), runtimePort.instanceId(), null, now));
            AgentTurn turn = turnDomainService.findById(run.getTurnId());
            turn.setStatus(TurnState.FAILED.name());
            turn.setErrorCode(AgentErrorCode.APPROVAL_EXPIRED.code());
            turn.setFinishedAt(now);
            turn.setVersion(turn.getVersion() + 1);
            turnDomainService.save(new SaveAgentTurnCommand(turn));
        }
        session.setActiveRunId(null);
        session.setLastActivityAt(now);
        session.setUpdatedAt(now);
        session.setVersion(session.getVersion() + 1);
        sessionDomainService.save(new SaveAgentSessionCommand(session));
        eventService.append(new AppendRunEventCommand(run.getId(), AgentEventType.RUN_FAILED, Map.of(
                "code", AgentErrorCode.APPROVAL_EXPIRED.code(),
                "message", AgentErrorCode.APPROVAL_EXPIRED.message())));
    }

    private AgentRun requireOwnedRun(Long userId, String runId) {
        AgentRun run = runDomainService.findById(runId);
        if (run == null) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        AgentSession session = sessionDomainService.findById(run.getSessionId());
        if (session == null || !userId.equals(session.getOwnerUserId())) {
            throw new AgentException(AgentErrorCode.RUN_NOT_FOUND);
        }
        return run;
    }

    private ApprovalResult toResult(AgentApproval approval) {
        ApprovalResult result = approvalAssembler.toResult(approval);
        result.setToolCallKeys(readKeys(approval.getToolCallKeysJson()));
        return result;
    }

    private List<String> readKeys(String json) {
        return jsonCodec.read(json, new TypeReference<>() {
        }, AgentErrorCode.APPROVAL_SERIALIZATION_FAILED);
    }

    private String writeJson(Object value) {
        return jsonCodec.write(value, AgentErrorCode.APPROVAL_SERIALIZATION_FAILED);
    }

    private String hash(List<?> decisions) {
        return AgentInputSupport.hash(
                jsonCodec.write(decisions, AgentErrorCode.APPROVAL_HASH_FAILED));
    }
}
