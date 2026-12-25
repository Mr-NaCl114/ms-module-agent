package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;

/**
 * 运行聚合 Mapper，所有迁移均使用状态前置条件。
 */
@Mapper
public interface AgentRunMapper extends BaseMapper<AgentRunRow> {

    int claimAccepted(
            @Param("runId") String runId,
            @Param("ownerInstance") String ownerInstance,
            @Param("leaseUntil") Instant leaseUntil,
            @Param("updatedAt") Instant updatedAt);

    int transition(
            @Param("runId") String runId,
            @Param("expectedState") String expectedState,
            @Param("targetState") String targetState,
            @Param("errorCode") String errorCode,
            @Param("errorMessage") String errorMessage,
            @Param("updatedAt") Instant updatedAt);

    AgentRunRow selectForUpdate(@Param("runId") String runId);

    int updateLastEventSeq(
            @Param("runId") String runId,
            @Param("seq") Long seq,
            @Param("updatedAt") Instant updatedAt);
}
