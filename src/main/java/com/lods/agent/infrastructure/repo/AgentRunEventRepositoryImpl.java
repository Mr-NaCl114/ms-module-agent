package com.lods.agent.infrastructure.repo;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.run.AgentRunEventCursorQuery;
import com.lods.agent.domain.model.run.AppendAgentRunEventCommand;
import com.lods.agent.domain.port.AgentRunEventRepository;
import com.lods.agent.infrastructure.assembler.PersistenceAssembler;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import com.lods.agent.infrastructure.repo.mapper.AgentRunEventMapper;
import com.lods.agent.infrastructure.repo.mapper.AgentRunMapper;
import com.lods.types.error.ProjectException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 运行事件仓储实现，通过锁 Run 行分配单调递增序号并写入事件表。
 */
@Repository
@RequiredArgsConstructor
public class AgentRunEventRepositoryImpl implements AgentRunEventRepository {

    private final AgentRunEventMapper eventMapper;
    private final AgentRunMapper runMapper;
    private final PersistenceAssembler assembler;

    @Override
    public AgentRunEvent append(AppendAgentRunEventCommand command) {
        AgentRunRow run = runMapper.selectForUpdate(command.getRunId());
        if (ObjectUtils.isEmpty(run)) {
            throw ProjectException.of(AgentErrorCode.RUN_NOT_FOUND);
        }
        long nextSeq = ObjectUtils.getIfNull(run.getLastEventSeq(), 0L) + 1L;
        long seq = Math.max(
                nextSeq,
                ObjectUtils.getIfNull(command.getSeq(), nextSeq));
        AgentRunEvent event = AgentRunEvent.builder()
                .runId(command.getRunId())
                .seq(seq)
                .type(command.getType())
                .payload(command.getPayload())
                .occurredAt(command.getOccurredAt())
                .build();
        AgentRunEventRow row = assembler.toRow(event);
        eventMapper.insert(row);
        runMapper.updateLastEventSeq(command.getRunId(), seq, command.getOccurredAt());
        return event;
    }

    @Override
    public List<AgentRunEvent> findAfter(AgentRunEventCursorQuery query) {
        return eventMapper.findAfter(query.getRunId(), query.getAfterSeq()).stream()
                .map(assembler::toDomain)
                .toList();
    }
}
