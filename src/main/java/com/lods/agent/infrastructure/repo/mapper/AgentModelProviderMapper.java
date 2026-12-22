package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.provider.AgentModelProviderRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 模型供应商表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.provider.ModelProviderDomainService} -> 供应商表。
 */
@Mapper
public interface AgentModelProviderMapper extends BaseMapper<AgentModelProviderRow> {

    AgentModelProviderRow selectGlobalDefault();

    List<AgentModelProviderRow> selectAvailableForUser(@Param("userId") Long userId);

    AgentModelProviderRow selectAvailableById(@Param("providerId") Long providerId,
                                              @Param("userId") Long userId);
}
