package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Run 事件表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.run.AgentRunEventDomainService} -> Run 事件表。
 */
@Mapper
public interface AgentRunEventMapper extends BaseMapper<AgentRunEventRow> {

    List<AgentRunEventRow> selectAfter(@Param("runId") String runId,
                                       @Param("afterSeq") long afterSeq);

    int deleteOlderThan(@Param("before") LocalDateTime before);
}
