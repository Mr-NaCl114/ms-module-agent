package com.lods.agent.infrastructure.model.session;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_session")
public class AgentSessionRow {
    @TableId
    private String id;
    private Long ownerUserId;
    private Long providerId;
    private Long agentDefinitionId;
    private String title;
    private String status;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String activeRunId;
    private LocalDateTime lastActivityAt;
    private LocalDateTime expiresAt;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
