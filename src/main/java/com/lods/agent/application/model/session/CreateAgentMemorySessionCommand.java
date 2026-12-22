package com.lods.agent.application.model.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAgentMemorySessionCommand {
    private String sessionId;
    private Duration timeToLive;
    private Map<String, Object> metadata;
}
