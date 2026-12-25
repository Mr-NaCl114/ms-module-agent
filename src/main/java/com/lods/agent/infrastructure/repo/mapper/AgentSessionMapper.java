package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.session.AgentSessionRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;

/**
 * 会话表 Mapper，负责活动运行槽的条件写入。
 */
@Mapper
public interface AgentSessionMapper extends BaseMapper<AgentSessionRow> {

    int activateRun(
            @Param("sessionId") String sessionId,
            @Param("ownerUserId") Long ownerUserId,
            @Param("runId") String runId,
            @Param("updatedAt") Instant updatedAt);

    int releaseRun(
            @Param("sessionId") String sessionId,
            @Param("runId") String runId,
            @Param("updatedAt") Instant updatedAt);
}
