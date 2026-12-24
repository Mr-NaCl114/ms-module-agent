package com.lods.agent.domain.model.session;

import com.lods.agent.model.session.SessionStatus;
import lombok.*;

import java.time.Instant;

/**
 * Agent 会话领域对象，记录归属、活动运行槽和生命周期状态。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class AgentSession {
    private String id;
    private Long ownerUserId;
    private String agentCode;
    private SessionStatus status;
    private String activeRunId;
    private Integer version;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant closedAt;
}
