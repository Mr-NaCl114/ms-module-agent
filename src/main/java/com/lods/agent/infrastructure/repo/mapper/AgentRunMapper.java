package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.Instant;

/**
 * 运行聚合 Mapper，所有迁移均使用状态前置条件。
 */
@Mapper
public interface AgentRunMapper extends BaseMapper<AgentRunRow> {

    @Update("""
            UPDATE ms_agent_run
               SET state = 'PREPARING',
                   owner_instance = #{ownerInstance},
                   lease_until = #{leaseUntil},
                   version = version + 1,
                   updated_at = #{updatedAt}
             WHERE id = #{runId}
               AND state = 'ACCEPTED'
            """)
    int claimAccepted(
            @Param("runId") String runId,
            @Param("ownerInstance") String ownerInstance,
            @Param("leaseUntil") Instant leaseUntil,
            @Param("updatedAt") Instant updatedAt);

    @Update("""
            UPDATE ms_agent_run
               SET state = #{targetState},
                   error_code = #{errorCode},
                   error_message = #{errorMessage},
                   version = version + 1,
                   updated_at = #{updatedAt},
                   finished_at = CASE
                       WHEN #{targetState} IN ('COMPLETED', 'FAILED', 'CANCELLED', 'INTERRUPTED')
                           THEN #{updatedAt}
                       ELSE finished_at
                   END
             WHERE id = #{runId}
               AND state = #{expectedState}
            """)
    int transition(
            @Param("runId") String runId,
            @Param("expectedState") String expectedState,
            @Param("targetState") String targetState,
            @Param("errorCode") String errorCode,
            @Param("errorMessage") String errorMessage,
            @Param("updatedAt") Instant updatedAt);

    @Select("SELECT * FROM ms_agent_run WHERE id = #{runId} FOR UPDATE")
    AgentRunRow selectForUpdate(@Param("runId") String runId);

    @Update("""
            UPDATE ms_agent_run
               SET last_event_seq = #{seq},
                   updated_at = #{updatedAt}
             WHERE id = #{runId}
            """)
    int updateLastEventSeq(
            @Param("runId") String runId,
            @Param("seq") Long seq,
            @Param("updatedAt") Instant updatedAt);
}
