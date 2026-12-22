package com.lods.agent.infrastructure.springai;

import com.lods.agent.application.port.AgentToolCatalog;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Primary
public class NoopAgentToolCatalog implements AgentToolCatalog {
    @Override
    public List<String> names() {
        return List.of();
    }
}
