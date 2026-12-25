package com.lods.agent.interfaces.model.session;

import lombok.*;

import java.time.Instant;

/**
 * 会话 HTTP 响应模型。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class SessionView {
    private String id;
    private String ownerUserId;
    private String agentCode;
    private String status;
    private String activeRunId;
    private Integer version;
    private Instant createdAt;
    private Instant updatedAt;
}
