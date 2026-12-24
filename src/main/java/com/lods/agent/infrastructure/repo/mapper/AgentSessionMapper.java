package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.Instant;

/**
 * 会话表 Mapper，负责活动运行槽的条件写入。
 */
@Mapper
public interface AgentSessionMapper extends BaseMapper<AgentSessionRow> {

    @Update("""
            UPDATE ms_agent_session
               SET active_run_id = #{runId},
                   version = version + 1,
                   updated_at = #{updatedAt}
             WHERE id = #{sessionId}
               AND owner_user_id = #{ownerUserId}
               AND status = 'ACTIVE'
               AND active_run_id IS NULL
            """)
    int activateRun(
            @Param("sessionId") String sessionId,
            @Param("ownerUserId") Long ownerUserId,
            @Param("runId") String runId,
            @Param("updatedAt") Instant updatedAt);

    @Update("""
            UPDATE ms_agent_session
               SET active_run_id = NULL,
                   version = version + 1,
                   updated_at = #{updatedAt}
             WHERE id = #{sessionId}
               AND active_run_id = #{runId}
            """)
    int releaseRun(
            @Param("sessionId") String sessionId,
            @Param("runId") String runId,
            @Param("updatedAt") Instant updatedAt);
}
