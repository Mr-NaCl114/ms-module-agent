package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.turn.AgentTurnRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.Instant;

/**
 * 轮次表 Mapper。
 */
@Mapper
public interface AgentTurnMapper extends BaseMapper<AgentTurnRow> {

    @Select("""
            SELECT *
              FROM ms_agent_turn
             WHERE session_id = #{sessionId}
               AND idempotency_key = #{idempotencyKey}
            """)
    AgentTurnRow findByIdempotency(
            @Param("sessionId") String sessionId,
            @Param("idempotencyKey") String idempotencyKey);

    @Update("""
            UPDATE ms_agent_turn
               SET run_id = #{runId},
                   version = version + 1
             WHERE id = #{turnId}
               AND run_id IS NULL
            """)
    int assignRun(@Param("turnId") String turnId, @Param("runId") String runId);

    @Update("""
            UPDATE ms_agent_turn
               SET status = #{status},
                   response_text = #{responseText},
                   error_code = #{errorCode},
                   finished_at = #{finishedAt},
                   version = version + 1
             WHERE id = #{turnId}
            """)
    int updateStatus(
            @Param("turnId") String turnId,
            @Param("status") String status,
            @Param("responseText") String responseText,
            @Param("errorCode") String errorCode,
            @Param("finishedAt") Instant finishedAt);
}
