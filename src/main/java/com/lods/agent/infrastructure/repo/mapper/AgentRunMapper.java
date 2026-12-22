package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.run.AgentRunRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Run 主表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.run.AgentRunDomainService} -> Run 状态机。
 */
@Mapper
public interface AgentRunMapper extends BaseMapper<AgentRunRow> {

    AgentRunRow selectForUpdate(@Param("id") String id);

    int transition(@Param("runId") String runId,
                   @Param("fromStatus") String fromStatus,
                   @Param("toStatus") String toStatus,
                   @Param("version") int version,
                   @Param("owner") String owner,
                   @Param("leaseUntil") LocalDateTime leaseUntil,
                   @Param("now") LocalDateTime now);

    int heartbeat(@Param("owner") String owner,
                  @Param("leaseUntil") LocalDateTime leaseUntil,
                  @Param("now") LocalDateTime now);

    int advanceEventSeq(@Param("runId") String runId,
                        @Param("expectedSeq") long expectedSeq,
                        @Param("newSeq") long newSeq,
                        @Param("now") LocalDateTime now);

    int completeRun(@Param("runId") String runId,
                    @Param("fromStatus") String fromStatus,
                    @Param("version") int version,
                    @Param("usageJson") String usageJson,
                    @Param("now") LocalDateTime now);

    int failRun(@Param("runId") String runId,
                @Param("fromStatus") String fromStatus,
                @Param("version") int version,
                @Param("errorCode") String errorCode,
                @Param("errorMessage") String errorMessage,
                @Param("now") LocalDateTime now);

    int interruptExpired(@Param("runId") String runId,
                         @Param("owner") String owner,
                         @Param("now") LocalDateTime now);

    List<String> selectExpiredRunIds(@Param("now") LocalDateTime now);
}
