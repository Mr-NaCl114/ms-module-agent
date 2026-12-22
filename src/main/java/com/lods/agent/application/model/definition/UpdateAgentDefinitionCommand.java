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
public class UpdateAgentDefinitionCommand {
    private String name;
    private String roleDescription;
    private String systemPrompt;
    private String toolPrompt;
    private Boolean enabled;
    private LocalDateTime now;
}
