package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.port.AgentEventSink;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

import java.time.Clock;
import java.util.UUID;

/**
 * 工具回调装饰器，在真实工具执行前后通过 ToolContext 发送 Agent 工具生命周期事件。
 */
@RequiredArgsConstructor
final class EventAwareToolCallback implements ToolCallback {

    private static final int MAX_TOOL_RESULT_LENGTH = 2000;

    private final ToolCallback delegate;
    private final Clock clock;

    @Override
    public @NonNull ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public @NonNull ToolMetadata getToolMetadata() {
        return delegate.getToolMetadata();
    }

    @Override
    public @NonNull String call(@NonNull String toolInput) {
        return delegate.call(toolInput);
    }

    @Override
    public @NonNull String call(@NonNull String toolInput, ToolContext toolContext) {
        AgentEventSink eventSink = eventSink(toolContext);
        if (eventSink == null) {
            return delegate.call(toolInput, toolContext);
        }
        String toolName = delegate.getToolDefinition().name();
        String toolCallId = "tool-" + UUID.randomUUID();
        emitToolEvent(eventSink, toolContext,
                AgentCoreEventType.TOOL_STARTED, toolName, toolCallId, null, null);
        try {
            String result = delegate.call(toolInput, toolContext);
            emitToolEvent(eventSink, toolContext,
                    AgentCoreEventType.TOOL_COMPLETED, toolName, toolCallId,
                    toolResult(result), null);
            return result;
        } catch (RuntimeException exception) {
            emitToolEvent(eventSink, toolContext,
                    AgentCoreEventType.TOOL_COMPLETED, toolName, toolCallId, null, exception);
            throw exception;
        }
    }

    private AgentEventSink eventSink(ToolContext toolContext) {
        if (toolContext == null) {
            return null;
        }
        Object eventSink = toolContext.getContext().get(
                SpringAiModelInvocationAdapter.EVENT_SINK_KEY);
        return eventSink instanceof AgentEventSink sink ? sink : null;
    }

    private void emitToolEvent(
            AgentEventSink eventSink,
            ToolContext toolContext,
            AgentCoreEventType type,
            String toolName,
            String toolCallId,
            String toolResult,
            RuntimeException exception) {
        String errorMessage = exception == null
                ? null
                : StringUtils.left(
                        StringUtils.defaultIfBlank(
                                exception.getMessage(),
                                exception.getClass().getSimpleName()),
                        500);
        eventSink.emit(AgentCoreEvent.builder()
                .sessionId(contextString(
                        toolContext, SpringAiModelInvocationAdapter.SESSION_ID_KEY))
                .runId(contextString(
                        toolContext, SpringAiModelInvocationAdapter.RUN_ID_KEY))
                .type(type)
                .occurredAt(clock.instant())
                .toolName(toolName)
                .toolCallId(toolCallId)
                .toolResult(toolResult)
                .errorCode(errorMessage == null ? null : "TOOL_CALL_FAILED")
                .errorMessage(errorMessage)
                .build());
    }

    private String toolResult(String result) {
        if (StringUtils.isEmpty(result)) {
            return null;
        }
        return result.length() <= MAX_TOOL_RESULT_LENGTH
                ? result
                : StringUtils.left(result, MAX_TOOL_RESULT_LENGTH) + "…（已截断）";
    }

    private String contextString(ToolContext toolContext, String key) {
        Object value = toolContext == null
                ? null
                : toolContext.getContext().get(key);
        return value instanceof String text ? text : "";
    }
}
