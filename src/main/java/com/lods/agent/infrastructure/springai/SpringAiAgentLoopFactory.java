package com.lods.agent.infrastructure.springai;

import com.lods.agent.application.port.AgentLoopFactory;
import com.lods.agent.application.model.run.AgentLoopCreateCommand;
import com.lods.agent.core.model.model.AgentModelTurn;
import com.lods.agent.core.model.tool.AgentToolExecutionResult;
import com.lods.agent.core.spi.AgentLoopPort;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.ai.openai.responses.OpenAiResponsesChatOptions;
import org.springframework.ai.session.SessionService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpringAiAgentLoopFactory implements AgentLoopFactory {

    private final SessionService sessionService;
    private final ToolCallingManager toolCallingManager;
    private final SpringAiToolCallbacks toolCatalog;

    @Override
    public AgentLoopPort<AgentModelTurn, AgentToolExecutionResult> create(AgentLoopCreateCommand command) {
        OpenAiResponsesChatOptions.Builder options = OpenAiResponsesChatOptions.builder()
                .baseUrl(command.getBaseUrl())
                .apiKey(command.getApiKey())
                .model(command.getModel())
                .maxOutputTokens(command.getMaxOutputTokens())
                .truncation("disabled")
                .parallelToolCalls(false)
                .strict(false);
        if (command.getReasoningEffort() != null) {
            options.reasoningEffort(command.getReasoningEffort().code());
        }
        if (!toolCatalog.callbacks().isEmpty()) {
            options.toolCallbacks(toolCatalog.callbacks());
        }
        OpenAiResponsesChatOptions chatOptions = options.build();
        ChatModel chatModel = OpenAiResponsesChatModel.builder()
                .options(chatOptions)
                .toolCallingManager(toolCallingManager)
                .build();
        OpenAiResponsesChatOptions summaryOptions = OpenAiResponsesChatOptions.builder()
                .baseUrl(command.getBaseUrl())
                .apiKey(command.getApiKey())
                .model(command.getModel())
                .maxOutputTokens(Math.min(command.getMaxOutputTokens(), 1500))
                .truncation("disabled")
                .build();
        ChatModel summaryModel = OpenAiResponsesChatModel.builder()
                .options(summaryOptions)
                .toolCallingManager(toolCallingManager)
                .build();
        return new SpringAiAgentLoop(
                sessionService, toolCallingManager, chatModel, summaryModel, chatOptions);
    }
}
