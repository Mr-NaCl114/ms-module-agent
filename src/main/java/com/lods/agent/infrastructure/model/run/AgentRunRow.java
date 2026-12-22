package com.lods.agent.infrastructure.model.run;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_run")
public class AgentRunRow {
    @TableId
    private String id;
    private String turnId;
    private String sessionId;
    private String status;
    private String ownerInstance;
    private LocalDateTime leaseUntil;
    private Integer version;
    private Long lastEventSeq;
    private String configSnapshotJson;
    private String usageJson;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
