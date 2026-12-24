package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.model.event.AgentCoreEvent;
import com.lods.agent.core.model.event.AgentCoreEventType;
import com.lods.agent.core.port.AgentEventSink;
import com.lods.agent.infrastructure.model.tool.DemoEchoData;
import com.lods.agent.infrastructure.model.tool.DemoEchoRequest;
import com.lods.agent.infrastructure.model.tool.DemoEchoResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/**
 * 内置只读演示工具：截断长文本、发出工具开始/完成事件并返回固定结构。
 */
public class DemoEchoFunction implements Function<DemoEchoRequest, DemoEchoResponse> {

    private static final int MAX_TEXT_LENGTH = 2000;

    private final String sessionId;
    private final String runId;
    private final AgentEventSink eventSink;

    public DemoEchoFunction(String sessionId, String runId, AgentEventSink eventSink) {
        this.sessionId = sessionId;
        this.runId = runId;
        this.eventSink = eventSink;
    }

    @Override
    public DemoEchoResponse apply(DemoEchoRequest request) {
        String callId = UUID.randomUUID().toString();
        emit(AgentCoreEventType.TOOL_STARTED, callId, null, null);
        String input = request == null || request.getText() == null ? "" : request.getText();
        List<String> warnings = new ArrayList<>();
        String output = input;
        if (input.length() > MAX_TEXT_LENGTH) {
            output = input.substring(0, MAX_TEXT_LENGTH);
            warnings.add("OUTPUT_TRUNCATED");
        }
        DemoEchoResponse response = DemoEchoResponse.builder()
                .success(true)
                .data(DemoEchoData.builder().text(output).build())
                .warnings(warnings)
                .build();
        emit(AgentCoreEventType.TOOL_COMPLETED, callId, null, null);
        return response;
    }

    private void emit(
            AgentCoreEventType type,
            String callId,
            String errorCode,
            String errorMessage) {
        if (eventSink == null) {
            return;
        }
        eventSink.emit(AgentCoreEvent.builder()
                .sessionId(sessionId)
                .runId(runId)
                .type(type)
                .occurredAt(Instant.now())
                .toolName("demo_echo")
                .toolCallId(callId)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build());
    }
}
