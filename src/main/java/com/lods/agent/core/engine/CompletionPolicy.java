package com.lods.agent.core.engine;

import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionStatus;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelResponse;

/**
 * 完成判定策略，禁止把截断、内容过滤或异常结束误判为正常完成。
 */
public class CompletionPolicy {

    public AgentExecutionOutcome judge(AgentModelResponse response) {
        AgentModelFinishReason reason = response.getFinishReason() == null
                ? AgentModelFinishReason.OTHER
                : response.getFinishReason();
        return switch (reason) {
            case COMPLETED -> AgentExecutionOutcome.builder()
                    .status(AgentExecutionStatus.COMPLETED)
                    .finalText(response.getText())
                    .usage(response.getUsage())
                    .build();
            case TRUNCATED -> failed("OUTPUT_TRUNCATED", response.getUsage(), response.getDetail());
            case FILTERED -> failed("CONTENT_FILTERED", response.getUsage(), response.getDetail());
            case OTHER -> failed("PROVIDER_STOP_REASON", response.getUsage(), response.getDetail());
        };
    }

    private AgentExecutionOutcome failed(
            String code, com.lods.agent.core.model.model.AgentModelUsage usage, String detail) {
        return AgentExecutionOutcome.builder()
                .status(AgentExecutionStatus.FAILED)
                .errorCode(code)
                .errorMessage(detail == null || detail.isBlank() ? code : truncate(detail))
                .usage(usage)
                .build();
    }

    private String truncate(String value) {
        return value.length() <= 500 ? value : value.substring(0, 500);
    }
}
