package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.run.AgentRunEventRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 运行事件表 Mapper。
 */
@Mapper
public interface AgentRunEventMapper extends BaseMapper<AgentRunEventRow> {

    @Select("""
            SELECT *
              FROM ms_agent_run_event
             WHERE run_id = #{runId}
               AND seq > #{afterSeq}
             ORDER BY seq ASC
            """)
    List<AgentRunEventRow> findAfter(
            @Param("runId") String runId,
            @Param("afterSeq") long afterSeq);
}
