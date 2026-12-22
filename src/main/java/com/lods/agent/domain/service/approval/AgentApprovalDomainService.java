package com.lods.agent.domain.service.approval;

import com.lods.agent.domain.model.approval.ApprovalDecisionKeysCommand;
import com.lods.agent.domain.model.approval.CancelPendingApprovalCommand;
import com.lods.agent.domain.model.approval.CreateAgentApprovalCommand;
import com.lods.agent.domain.model.approval.ExpireAgentApprovalCommand;
import com.lods.agent.domain.model.approval.ResolveAgentApprovalCommand;
import com.lods.agent.domain.model.approval.SaveAgentApprovalCommand;

import com.lods.agent.domain.model.approval.AgentApproval;
import com.lods.agent.domain.model.approval.ApprovalState;
import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.infrastructure.model.approval.PersistAgentApprovalCommand;
import com.lods.agent.infrastructure.repo.AgentApprovalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.HashSet;

/**
 * 审批记录持久化与待审批查询。
 * 核心跳转：{@link com.lods.agent.application.service.approval.ApprovalService} -> {@link AgentApprovalDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class AgentApprovalDomainService {
    private final AgentApprovalRepository repository;
    private final AgentPersistenceAssembler assembler;

    public AgentApproval findById(String id) {
        return assembler.toModel(repository.findById(id));
    }

    public AgentApproval findByRun(String runId) {
        return assembler.toModel(repository.findByRun(runId));
    }

    public AgentApproval findByRunForUpdate(String runId) {
        return assembler.toModel(repository.findByRunForUpdate(runId));
    }

    public AgentApproval findByIdForUpdate(String id) {
        return assembler.toModel(repository.findByIdForUpdate(id));
    }

    public List<AgentApproval> findPendingExpired(LocalDateTime now) {
        return repository.findPendingExpired(now).stream()
                .map(assembler::toModel)
                .toList();
    }

    public void save(SaveAgentApprovalCommand command) {
        repository.save(new PersistAgentApprovalCommand(
                assembler.toRow(command.getApproval())));
    }

    public AgentApproval createPending(CreateAgentApprovalCommand command) {
        AgentApproval approval = new AgentApproval();
        approval.setId(java.util.UUID.randomUUID().toString());
        approval.setRunId(command.getRunId());
        approval.setPausedSessionEventId(command.getPausedSessionEventId());
        approval.setToolCallKeysJson(command.getToolCallKeysJson());
        approval.setStatus(ApprovalState.PENDING.name());
        approval.setVersion(0);
        approval.setExpiresAt(command.getExpiresAt());
        approval.setCreatedAt(command.getNow());
        approval.setUpdatedAt(command.getNow());
        save(new SaveAgentApprovalCommand(approval));
        return approval;
    }

    public AgentApproval resolve(ResolveAgentApprovalCommand command) {
        AgentApproval approval = findByRunForUpdate(command.getRunId());
        if (approval == null) {
            throw new AgentException(AgentErrorCode.APPROVAL_NOT_FOUND);
        }
        if (ApprovalState.RESOLVED.name().equals(approval.getStatus())) {
            if (command.getIdempotencyKey().equals(approval.getIdempotencyKey())
                    && command.getDecisionHash().equals(approval.getDecisionHash())) {
                return approval;
            }
            throw new AgentException(AgentErrorCode.APPROVAL_ALREADY_RESOLVED);
        }
        if (!ApprovalState.PENDING.name().equals(approval.getStatus())
                || approval.getExpiresAt().isBefore(command.getNow())) {
            throw new AgentException(AgentErrorCode.APPROVAL_NOT_FOUND);
        }
        if (!Integer.valueOf(approval.getVersion()).equals(command.getExpectedVersion())) {
            throw new AgentException(AgentErrorCode.APPROVAL_VERSION_CONFLICT);
        }
        approval.setStatus(ApprovalState.RESOLVED.name());
        approval.setDecisionsJson(command.getDecisionsJson());
        approval.setVersion(approval.getVersion() + 1);
        approval.setIdempotencyKey(command.getIdempotencyKey());
        approval.setDecisionHash(command.getDecisionHash());
        approval.setResolvedAt(command.getNow());
        approval.setResolvedByUserId(command.getResolvedByUserId());
        approval.setUpdatedAt(command.getNow());
        save(new SaveAgentApprovalCommand(approval));
        return approval;
    }

    public void expire(ExpireAgentApprovalCommand command) {
        AgentApproval approval = findByRunForUpdate(command.getRunId());
        if (approval == null || !ApprovalState.PENDING.name().equals(approval.getStatus())) {
            return;
        }
        approval.setStatus(ApprovalState.EXPIRED.name());
        approval.setVersion(approval.getVersion() + 1);
        approval.setUpdatedAt(command.getNow());
        save(new SaveAgentApprovalCommand(approval));
    }

    public void cancelPending(CancelPendingApprovalCommand command) {
        AgentApproval approval = findByRunForUpdate(command.getRunId());
        if (approval != null && ApprovalState.PENDING.name().equals(approval.getStatus())) {
            approval.setStatus(ApprovalState.CANCELLED.name());
            approval.setVersion(approval.getVersion() + 1);
            approval.setUpdatedAt(command.getNow());
            save(new SaveAgentApprovalCommand(approval));
        }
    }

    public void validateDecisionKeys(ApprovalDecisionKeysCommand command) {
        java.util.Set<String> requested = new HashSet<>();
        for (String key : command.getRequestedKeys()) {
            if (!requested.add(key)) {
                throw new AgentException(AgentErrorCode.APPROVAL_DUPLICATE_DECISION);
            }
        }
        if (!requested.equals(new HashSet<>(command.getExpectedKeys()))) {
            throw new AgentException(AgentErrorCode.APPROVAL_DECISIONS_INCOMPLETE);
        }
    }
}
