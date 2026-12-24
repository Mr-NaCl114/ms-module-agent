package com.lods.agent.infrastructure.model.run;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * ms_agent_run 持久化行。
 */
@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_run")
public class AgentRunRow {
    @TableId
    private String id;
    private String sessionId;
    private String turnId;
    private String state;
    private String ownerInstance;
    private Instant leaseUntil;
    private Long lastEventSeq;
    private String errorCode;
    private String errorMessage;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant finishedAt;
    private Integer version;
}
