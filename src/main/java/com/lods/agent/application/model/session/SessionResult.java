package com.lods.agent.application.model.session;

import com.lods.agent.model.session.SessionStatus;
import lombok.*;

import java.time.Instant;

/**
 * 会话应用层查询结果。
 */
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class SessionResult {
    private String id;
    private Long ownerUserId;
    private String agentCode;
    private SessionStatus status;
    private String activeRunId;
    private Integer version;
    private Instant createdAt;
    private Instant updatedAt;
}
