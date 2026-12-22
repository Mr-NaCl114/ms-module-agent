package com.lods.agent.application.model.definition;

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
public class AgentDefinitionResult {
    private Long id;
    private String agentCode;
    private String name;
    private String roleDescription;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean enabled;
    private Integer version;
    private LocalDateTime updatedAt;
}
