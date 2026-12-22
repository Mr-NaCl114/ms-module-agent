package com.lods.agent.core.prompt;

import com.lods.agent.core.model.engine.AgentExecutionRequest;

/**
 * 系统规则、职责和工具规则的纯文本组装。
 * 核心跳转：Agent 循环 -> 模型调用。
 */
public final class SystemPromptAssembler {

    private static final String BASE_RULES = """
            Follow the configured role and answer the user's request.
            Never claim a tool ran unless its result is present.
            Do not expose hidden reasoning, secrets, stack traces, or internal database fields.
            Finish with a direct user-facing answer when no more tool calls are needed.
            """;

    public String assemble(AgentExecutionRequest request) {
        return """
                %s

                Agent: %s
                Responsibility:
                %s

                Tool rules:
                %s
                """.formatted(
                BASE_RULES,
                request.agentName(),
                request.systemPrompt() + "\n" + request.roleDescription(),
                request.toolPrompt());
    }
}
