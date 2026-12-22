package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.approval.PersistAgentApprovalCommand;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lods.agent.domain.model.approval.ApprovalState;
import com.lods.agent.infrastructure.repo.mapper.AgentApprovalMapper;
import com.lods.agent.infrastructure.model.approval.AgentApprovalRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent 审批数据库仓储。
 * 核心跳转：AgentApprovalDomainService -> AgentApprovalRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentApprovalRepository {
    private final AgentApprovalMapper mapper;

    public AgentApprovalRow findById(String id) {
        return mapper.selectById(id);
    }

    public AgentApprovalRow findByRun(String runId) {
        return mapper.selectOne(new LambdaQueryWrapper<AgentApprovalRow>()
                .eq(AgentApprovalRow::getRunId, runId)
                .orderByDesc(AgentApprovalRow::getCreatedAt)
                .orderByDesc(AgentApprovalRow::getId)
                .last("LIMIT 1"));
    }

    public AgentApprovalRow findByRunForUpdate(String runId) {
        return mapper.selectByRunForUpdate(runId);
    }

    public AgentApprovalRow findByIdForUpdate(String id) {
        return mapper.selectByIdForUpdate(id);
    }

    public List<AgentApprovalRow> findPendingExpired(LocalDateTime now) {
        return mapper.selectList(new LambdaQueryWrapper<AgentApprovalRow>()
                .eq(AgentApprovalRow::getStatus, ApprovalState.PENDING.name())
                .lt(AgentApprovalRow::getExpiresAt, now));
    }

    public void save(PersistAgentApprovalCommand command) {
        AgentApprovalRow row = command.getRow();
        if (row.getId() == null || mapper.selectById(row.getId()) == null) {
            mapper.insert(row);
        } else {
            mapper.updateById(row);
        }
    }
}
