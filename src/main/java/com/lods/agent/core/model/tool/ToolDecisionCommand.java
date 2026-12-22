package com.lods.agent.core.model.tool;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@AllArgsConstructor
@Accessors(fluent = true)
public class ToolDecisionCommand {
    private final String toolCallKey;
    private final boolean allowed;
    private final String reason;
}
