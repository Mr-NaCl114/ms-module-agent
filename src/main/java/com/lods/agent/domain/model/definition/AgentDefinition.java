package com.lods.agent.domain.model.definition;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class AgentDefinition {
    private Long id;
    private String systemKey;
    private String agentCode;
    private String name;
    private String roleDescription;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean enabled;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
