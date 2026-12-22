package com.lods.agent.infrastructure.repo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lods.agent.infrastructure.model.approval.AgentApprovalRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 审批表的 MyBatis 映射。
 * 核心跳转：{@link com.lods.agent.domain.service.approval.AgentApprovalDomainService} -> 审批表。
 */
@Mapper
public interface AgentApprovalMapper extends BaseMapper<AgentApprovalRow> {

    AgentApprovalRow selectByRunForUpdate(@Param("runId") String runId);

    AgentApprovalRow selectByIdForUpdate(@Param("id") String id);
}
