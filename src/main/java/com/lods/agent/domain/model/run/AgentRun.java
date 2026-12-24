package com.lods.agent.domain.model.run;

import com.lods.agent.model.run.RunState;
import lombok.*;

import java.time.Instant;

/**
 * Agent 运行聚合，承载状态、事件序号和终态原因。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentRun {
    private String id;
    private String sessionId;
    private String turnId;
    private RunState state;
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
