package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 轮次表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.turn.AgentTurnDomainService} -> 轮次表。
 */
@Mapper
public interface AgentTurnMapper extends BaseMapper<AgentTurnRow> {

    AgentTurnRow selectByIdempotency(@Param("sessionId") String sessionId,
                                     @Param("idempotencyKey") String idempotencyKey);
}
