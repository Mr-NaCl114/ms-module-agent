package com.lods.agent.interfaces.model.definition;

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
public class AgentDefinitionView {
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
