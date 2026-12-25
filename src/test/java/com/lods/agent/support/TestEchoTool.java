package com.lods.agent.support;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.port.AgentEventSink;
import com.lods.agent.infrastructure.springai.SpringAiModelInvocationAdapter;
import com.lods.beans.tool.FunctionToolTemplate;
import org.springframework.ai.chat.model.ToolContext;

import java.lang.reflect.Type;
import java.time.Clock;
import java.util.Map;

/**
 * 测试作用域的最小工具桩，只负责返回固定文本并验证通用工具上下文中的事件出口。
 */
public final class TestEchoTool
        extends FunctionToolTemplate<TestEchoTool.Request, Map<String, Object>> {

    public static final String TOOL_NAME = "test_echo";
    public static final String TOOL_CALL_ID = "test-call-1";

    private final Clock clock;

    public TestEchoTool(Clock clock) {
        this.clock = clock;
    }

    @Override
    protected String toolName() {
        return TOOL_NAME;
    }

    @Override
    protected String toolDescription() {
        return "测试作用域回显工具";
    }

    @Override
    protected Type inputType() {
        return Request.class;
    }

    @Override
    public Map<String, Object> apply(Request request, ToolContext context) {
        emit(context, AgentCoreEventType.TOOL_STARTED);
        Map<String, Object> response = Map.of(
                "text",
                request == null || request.getText() == null ? "" : request.getText());
        emit(context, AgentCoreEventType.TOOL_COMPLETED);
        return response;
    }

    private void emit(ToolContext context, AgentCoreEventType type) {
        if (context == null || context.getContext() == null) {
            return;
        }
        Map<String, Object> values = context.getContext();
        if (!(values.get(SpringAiModelInvocationAdapter.EVENT_SINK_KEY)
                instanceof AgentEventSink eventSink)) {
            return;
        }
        String sessionId = values.get(SpringAiModelInvocationAdapter.SESSION_ID_KEY)
                instanceof String value ? value : "";
        String runId = values.get(SpringAiModelInvocationAdapter.RUN_ID_KEY)
                instanceof String value ? value : "";
        eventSink.emit(AgentCoreEvent.builder()
                .sessionId(sessionId)
                .runId(runId)
                .type(type)
                .occurredAt(clock.instant())
                .toolName(TOOL_NAME)
                .toolCallId(TOOL_CALL_ID)
                .build());
    }

    public static class Request {
        private String text;

        public Request() {
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }
}
