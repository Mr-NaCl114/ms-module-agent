package com.lods.agent.application.model.session;

import com.lods.agent.domain.model.run.ToolActivityStatus;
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
public class ToolActivityResult {
    private String callId;
    private String name;
    private ToolActivityStatus status;
}
