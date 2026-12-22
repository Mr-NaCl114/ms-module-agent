package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.definition.AgentDefinitionRow;
import org.apache.ibatis.annotations.Mapper;

/**
 * Agent 定义表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.definition.AgentDefinitionDomainService} -> 定义表。
 */
@Mapper
public interface AgentDefinitionMapper extends BaseMapper<AgentDefinitionRow> {
}
