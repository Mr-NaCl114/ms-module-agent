package com.lods.agent.application.model.session;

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
public class CreateAgentSessionData {
    private String id;
    private Long ownerUserId;
    private Long providerId;
    private Long agentDefinitionId;
    private String title;
    private LocalDateTime now;
    private Duration timeToLive;
    private Integer agentVersion;
    private String agentCode;
    private String model;
}
