package com.lods.agent.domain.model.session;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentSession {
    private String id;
    private Long ownerUserId;
    private Long providerId;
    private Long agentDefinitionId;
    private String title;
    private String status;
    private String activeRunId;
    private LocalDateTime lastActivityAt;
    private LocalDateTime expiresAt;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
