package com.lods.agent.infrastructure.model.approval;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_approval")
public class AgentApprovalRow {
    @TableId
    private String id;
    private String runId;
    private String pausedSessionEventId;
    private String toolCallKeysJson;
    private String decisionsJson;
    private String status;
    private Integer version;
    private String idempotencyKey;
    private String decisionHash;
    private LocalDateTime expiresAt;
    private LocalDateTime resolvedAt;
    private Long resolvedByUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
