package com.lods.agent.domain.service.run;

import com.lods.agent.domain.model.run.RunEventCursorQuery;
import com.lods.agent.domain.model.run.SaveAgentRunEventCommand;

import com.lods.agent.domain.assembler.AgentPersistenceAssembler;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.infrastructure.model.run.PersistAgentRunEventCommand;
import com.lods.agent.infrastructure.model.run.RunEventsAfterQuery;
import com.lods.agent.infrastructure.repo.AgentRunEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务事件持久化和增量查询。
 * 核心跳转：{@link com.lods.agent.application.service.run.AgentRunEventService} -> {@link AgentRunEventDomainService} -> Mapper。
 */
@Service
@RequiredArgsConstructor
public class AgentRunEventDomainService {
    private final AgentRunEventRepository repository;
    private final AgentPersistenceAssembler assembler;

    public List<AgentRunEvent> findAfter(RunEventCursorQuery query) {
        return repository.findAfter(new RunEventsAfterQuery(
                        query.getRunId(), query.getAfterSeq()))
                .stream().map(assembler::toModel).toList();
    }

    public void save(SaveAgentRunEventCommand command) {
        repository.save(new PersistAgentRunEventCommand(
                assembler.toRow(command.getEvent())));
    }

    public int deleteOlderThan(LocalDateTime before) {
        return repository.deleteOlderThan(before);
    }
}
