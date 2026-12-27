package com.lods.agent.support;

import com.lods.beans.tool.FunctionToolTemplate;
import org.springframework.ai.chat.model.ToolContext;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * 测试作用域的最小工具桩，只负责返回固定文本并验证通用工具上下文中的事件出口。
 */
public final class TestEchoTool
        extends FunctionToolTemplate<TestEchoTool.Request, Map<String, Object>> {

    public static final String TOOL_NAME = "test_echo";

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
        return Map.of(
                "text",
                request == null || request.getText() == null ? "" : request.getText());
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
