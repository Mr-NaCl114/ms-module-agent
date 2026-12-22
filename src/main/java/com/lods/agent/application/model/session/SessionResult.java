package com.lods.agent.application.model.session;

import com.lods.agent.domain.model.session.SessionState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResult {
    private String id;
    private String title;
    private Long providerId;
    private Long agentDefinitionId;
    private SessionState status;
    private String activeRunId;
    private LocalDateTime lastActivityAt;
    private LocalDateTime expiresAt;
    private Integer version;
}
