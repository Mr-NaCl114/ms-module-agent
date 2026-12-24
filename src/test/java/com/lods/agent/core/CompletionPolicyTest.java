package com.lods.agent.core;

import com.lods.agent.core.engine.CompletionPolicy;
import com.lods.agent.core.model.engine.AgentExecutionOutcome;
import com.lods.agent.core.model.engine.AgentExecutionStatus;
import com.lods.agent.core.model.model.AgentModelFinishReason;
import com.lods.agent.core.model.model.AgentModelResponse;
import com.lods.agent.core.model.model.AgentModelUsage;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CompletionPolicyTest {

    private final CompletionPolicy policy = new CompletionPolicy();

    @Test
    void mapsNormalCompletionToCompletedOutcome() {
        AgentModelUsage usage = AgentModelUsage.builder()
                .promptTokens(10)
                .completionTokens(5)
                .totalTokens(15)
                .build();
        AgentExecutionOutcome outcome = policy.judge(AgentModelResponse.builder()
                .text("answer")
                .finishReason(AgentModelFinishReason.COMPLETED)
                .usage(usage)
                .build());

        assertThat(outcome.getStatus()).isEqualTo(AgentExecutionStatus.COMPLETED);
        assertThat(outcome.getFinalText()).isEqualTo("answer");
        assertThat(outcome.getUsage()).isEqualTo(usage);
    }

    @Test
    void neverTreatsTruncationOrContentFilteringAsCompletion() {
        AgentExecutionOutcome truncated = policy.judge(AgentModelResponse.builder()
                .finishReason(AgentModelFinishReason.TRUNCATED)
                .detail("max_output_tokens")
                .build());
        AgentExecutionOutcome filtered = policy.judge(AgentModelResponse.builder()
                .finishReason(AgentModelFinishReason.FILTERED)
                .build());

        assertThat(truncated.getStatus()).isEqualTo(AgentExecutionStatus.FAILED);
        assertThat(truncated.getErrorCode()).isEqualTo("OUTPUT_TRUNCATED");
        assertThat(filtered.getStatus()).isEqualTo(AgentExecutionStatus.FAILED);
        assertThat(filtered.getErrorCode()).isEqualTo("CONTENT_FILTERED");
    }
}
