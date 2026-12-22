package com.lods.agent.infrastructure.repo;

import com.lods.agent.infrastructure.model.definition.PersistAgentDefinitionCommand;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lods.agent.infrastructure.repo.mapper.AgentDefinitionMapper;
import com.lods.agent.infrastructure.model.definition.AgentDefinitionRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Agent 定义数据库仓储。
 * 核心跳转：AgentDefinitionDomainService -> AgentDefinitionRepository -> Mapper。
 */
@Repository
@RequiredArgsConstructor
public class AgentDefinitionRepository {
    private final AgentDefinitionMapper mapper;

    public AgentDefinitionRow findDefault(String systemKey) {
        return mapper.selectOne(new LambdaQueryWrapper<AgentDefinitionRow>()
                .eq(AgentDefinitionRow::getSystemKey, systemKey));
    }

    public AgentDefinitionRow findById(Long id) {
        return mapper.selectById(id);
    }

    public void save(PersistAgentDefinitionCommand command) {
        AgentDefinitionRow row = command.getRow();
        if (row.getId() == null) {
            mapper.insert(row);
        } else {
            mapper.updateById(row);
        }
    }
}
