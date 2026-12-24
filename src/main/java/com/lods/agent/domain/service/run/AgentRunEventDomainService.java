package com.lods.agent.domain.service.run;

import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.run.AgentRunEventCursorQuery;
import com.lods.agent.domain.model.run.AppendAgentRunEventCommand;
import com.lods.agent.domain.port.AgentRunEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 运行事件领域服务，保持事件追加与回放均通过同一持久化契约。
 */
@Service
@RequiredArgsConstructor
public class AgentRunEventDomainService {

    private final AgentRunEventRepository eventRepository;

    public AgentRunEvent append(AppendAgentRunEventCommand command) {
        return eventRepository.append(command);
    }

    public List<AgentRunEvent> findAfter(AgentRunEventCursorQuery query) {
        return eventRepository.findAfter(query);
    }
}
