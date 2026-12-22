package com.lods.agent.application.model.turn;

import com.lods.agent.application.model.provider.ProviderCredential;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcceptTurnCommand {
    private Long userId;
    private String sessionId;
    private String idempotencyKey;
    private String content;
    private String requestHash;
    private String turnId;
    private String runId;
    private String ownerInstance;
    private LocalDateTime now;
    private LocalDateTime deadline;
    private Duration leaseDuration;
    private ProviderCredential providerCredential;
}
