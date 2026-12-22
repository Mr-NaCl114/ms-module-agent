package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.turn.PersistAgentTurnCommand;
import com.lods.agent.infrastructure.model.turn.FindTurnByIdempotencyQuery;

import com.lods.agent.infrastructure.repo.mapper.AgentTurnMapper;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Agent 轮次数据库仓储。
 * 核心跳转：AgentTurnDomainService -> AgentTurnRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentTurnRepository {
    private final AgentTurnMapper mapper;

    public AgentTurnRow findById(String id) {
        return mapper.selectById(id);
    }

    public AgentTurnRow findByIdempotency(FindTurnByIdempotencyQuery query) {
        return mapper.selectByIdempotency(query.getSessionId(), query.getIdempotencyKey());
    }

    public void save(PersistAgentTurnCommand command) {
        AgentTurnRow row = command.getRow();
        if (row.getId() == null || mapper.selectById(row.getId()) == null) {
            mapper.insert(row);
        } else {
            mapper.updateById(row);
        }
    }
}
