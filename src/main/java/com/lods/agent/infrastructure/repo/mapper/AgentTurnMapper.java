package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;

/**
 * 轮次表 Mapper。
 */
@Mapper
public interface AgentTurnMapper extends BaseMapper<AgentTurnRow> {

    int assignRun(@Param("turnId") String turnId, @Param("runId") String runId);

    int updateStatus(
            @Param("turnId") String turnId,
            @Param("status") String status,
            @Param("responseText") String responseText,
            @Param("errorCode") String errorCode,
            @Param("finishedAt") Instant finishedAt);
}
