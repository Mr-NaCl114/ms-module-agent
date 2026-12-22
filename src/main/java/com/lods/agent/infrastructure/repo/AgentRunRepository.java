package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.run.CompleteRunRecordCommand;
import com.lods.agent.infrastructure.model.run.AdvanceRunEventSeqCommand;
import com.lods.agent.infrastructure.model.run.FailRunRecordCommand;
import com.lods.agent.infrastructure.model.run.HeartbeatRunRecordCommand;
import com.lods.agent.infrastructure.model.run.InterruptRunRecordCommand;
import com.lods.agent.infrastructure.model.run.TransitionRunRecordCommand;
import com.lods.agent.infrastructure.model.run.PersistAgentRunCommand;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lods.agent.infrastructure.repo.mapper.AgentRunMapper;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent 任务状态、租约和事件序号数据库仓储。
 * 核心跳转：AgentRunDomainService -> AgentRunRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentRunRepository {
    private final AgentRunMapper mapper;

    public AgentRunRow findById(String id) {
        return mapper.selectById(id);
    }

    public AgentRunRow findForUpdate(String id) {
        return mapper.selectForUpdate(id);
    }

    public AgentRunRow findByTurnId(String turnId) {
        return mapper.selectOne(new LambdaQueryWrapper<AgentRunRow>()
                .eq(AgentRunRow::getTurnId, turnId));
    }

    public void save(PersistAgentRunCommand command) {
        AgentRunRow row = command.getRow();
        if (row.getId() == null || mapper.selectById(row.getId()) == null) {
            mapper.insert(row);
        } else {
            mapper.updateById(row);
        }
    }

    public int transition(TransitionRunRecordCommand command) {
        return mapper.transition(command.getRunId(), command.getFrom(), command.getTo(),
                command.getVersion(), command.getOwner(), command.getLeaseUntil(), command.getNow());
    }

    public int advanceEventSeq(AdvanceRunEventSeqCommand command) {
        return mapper.advanceEventSeq(
                command.getRunId(), command.getExpected(), command.getNext(), command.getNow());
    }

    public int heartbeat(HeartbeatRunRecordCommand command) {
        return mapper.heartbeat(command.getOwner(), command.getLeaseUntil(), command.getNow());
    }

    public List<String> expiredRunIds(LocalDateTime now) {
        return mapper.selectExpiredRunIds(now);
    }

    public int complete(CompleteRunRecordCommand command) {
        return mapper.completeRun(command.getRunId(), command.getFrom(), command.getVersion(),
                command.getUsageJson(), command.getNow());
    }

    public int fail(FailRunRecordCommand command) {
        return mapper.failRun(command.getRunId(), command.getFrom(), command.getVersion(),
                command.getCode(), command.getMessage(), command.getNow());
    }

    public int interruptExpired(InterruptRunRecordCommand command) {
        return mapper.interruptExpired(
                command.getRunId(), command.getOwner(), command.getNow());
    }
}
