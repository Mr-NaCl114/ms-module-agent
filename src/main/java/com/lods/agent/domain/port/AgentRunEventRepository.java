package com.lods.agent.domain.port;

import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.run.AgentRunEventCursorQuery;
import com.lods.agent.domain.model.run.AppendAgentRunEventCommand;

import java.util.List;

/**
 * 运行事件持久化端口，由 infrastructure 实现原子序号分配。
 */
public interface AgentRunEventRepository {

    AgentRunEvent append(AppendAgentRunEventCommand command);

    List<AgentRunEvent> findAfter(AgentRunEventCursorQuery query);
}
