package com.lods.agent.interfaces.model.definition;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class AgentDefinitionUpdateRequest {
    @NotBlank @Size(max = 128)
    private String name;
    @NotBlank @Size(max = 2000)
    private String roleDescription;
    @NotBlank @Size(max = 50_000)
    private String systemPrompt;
    @Size(max = 20_000)
    private String toolPrompt;
    @NotNull
    private Boolean enabled;
}
