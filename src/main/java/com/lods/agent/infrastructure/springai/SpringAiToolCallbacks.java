package com.lods.agent.infrastructure.springai;

import java.util.List;

import org.springframework.ai.tool.ToolCallback;

public interface SpringAiToolCallbacks {
    List<ToolCallback> callbacks();
}
