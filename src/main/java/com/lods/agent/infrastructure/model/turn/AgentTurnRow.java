package com.lods.agent.infrastructure.model.turn;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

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
    private LocalDateTime deadline;
    private Integer modelCalls;
    private Integer toolCalls;
    private String finalRunId;
    private String responseText;
    private String errorCode;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;
    private Integer version;
}
