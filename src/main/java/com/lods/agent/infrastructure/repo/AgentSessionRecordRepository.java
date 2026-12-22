package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.session.OwnedSessionLookupQuery;
import com.lods.agent.infrastructure.model.session.PersistAgentSessionCommand;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lods.agent.domain.model.session.SessionState;
import com.lods.agent.infrastructure.repo.mapper.AgentSessionMapper;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent 业务会话数据库仓储。
 * 核心跳转：AgentSessionDomainService -> AgentSessionRecordRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentSessionRecordRepository {
    private final AgentSessionMapper mapper;

    public AgentSessionRow findById(String id) {
        return mapper.selectById(id);
    }

    public AgentSessionRow findForUpdate(String id) {
        return mapper.selectForUpdate(id);
    }

    public List<AgentSessionRow> listOwned(OwnedSessionLookupQuery query) {
        return mapper.selectOwned(query.getUserId(), query.getLimit());
    }

    public void save(PersistAgentSessionCommand command) {
        AgentSessionRow row = command.getRow();
        if (row.getId() == null || mapper.selectById(row.getId()) == null) {
            mapper.insert(row);
        } else {
            mapper.updateById(row);
        }
    }

    public int expireActiveSessions(LocalDateTime now) {
        return mapper.update(null, new LambdaUpdateWrapper<AgentSessionRow>()
                .eq(AgentSessionRow::getStatus, SessionState.ACTIVE.name())
                .lt(AgentSessionRow::getExpiresAt, now)
                .set(AgentSessionRow::getStatus, SessionState.EXPIRED.name())
                .set(AgentSessionRow::getUpdatedAt, now));
    }
}
