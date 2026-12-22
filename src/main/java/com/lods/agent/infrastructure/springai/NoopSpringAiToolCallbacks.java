package com.lods.agent.infrastructure.springai;

import java.util.List;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class NoopSpringAiToolCallbacks implements SpringAiToolCallbacks {
    @Override
    public List<ToolCallback> callbacks() {
        return List.of();
    }
}
