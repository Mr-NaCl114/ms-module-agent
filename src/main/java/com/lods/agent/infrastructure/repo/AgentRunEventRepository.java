package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.run.RunEventsAfterQuery;
import com.lods.agent.infrastructure.model.run.PersistAgentRunEventCommand;

import com.lods.agent.infrastructure.repo.mapper.AgentRunEventMapper;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent 任务事件数据库仓储。
 * 核心跳转：AgentRunEventDomainService -> AgentRunEventRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentRunEventRepository {
    private final AgentRunEventMapper mapper;

    public List<AgentRunEventRow> findAfter(RunEventsAfterQuery query) {
        return mapper.selectAfter(query.getRunId(), query.getAfterSeq());
    }

    public void save(PersistAgentRunEventCommand command) {
        mapper.insert(command.getRow());
    }

    public int deleteOlderThan(LocalDateTime before) {
        return mapper.deleteOlderThan(before);
    }
}
