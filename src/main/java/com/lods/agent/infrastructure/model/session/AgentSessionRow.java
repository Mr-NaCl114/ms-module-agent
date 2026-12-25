package com.lods.agent.infrastructure.model.session;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * ms_agent_session 持久化行。
 */
@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_session")
public class AgentSessionRow {
    @TableId(type = IdType.INPUT)
    private String id;
    private Long ownerUserId;
    private String agentCode;
    private String status;
    private String activeRunId;
    private Integer version;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant closedAt;
}
