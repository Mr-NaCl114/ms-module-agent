package com.lods.agent.interfaces.model.session;

import com.lods.agent.domain.model.session.SessionState;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionView {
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
