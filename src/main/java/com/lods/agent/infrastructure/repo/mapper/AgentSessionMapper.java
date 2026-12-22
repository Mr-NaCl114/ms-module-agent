package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 业务会话表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.session.AgentSessionDomainService} -> 会话表。
 */
@Mapper
public interface AgentSessionMapper extends BaseMapper<AgentSessionRow> {

    AgentSessionRow selectForUpdate(@Param("id") String id);

    List<AgentSessionRow> selectOwned(@Param("userId") Long userId, @Param("limit") int limit);
}
