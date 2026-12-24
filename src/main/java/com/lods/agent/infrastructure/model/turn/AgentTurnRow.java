package com.lods.agent.infrastructure.model.turn;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * ms_agent_turn 持久化行。
 */
@Getter
@Setter
@NoArgsConstructor
@TableName("ms_agent_turn")
public class AgentTurnRow {
    @TableId
    private String id;
    private String sessionId;
    private String idempotencyKey;
    private String requestHash;
    private String content;
    private String status;
    private String runId;
    private String responseText;
    private String errorCode;
    private Instant createdAt;
    private Instant finishedAt;
    private Integer version;
}
