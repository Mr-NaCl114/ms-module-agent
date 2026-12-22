package com.lods.agent.infrastructure.springai;

import com.lods.agent.core.context.TokenCounterPort;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.tokenizer.TokenCountEstimator;
import org.springframework.stereotype.Component;

/**
 * Spring AI tokenizer 的核心预算适配器。
 * 核心跳转：ContextBudget -> JTokkitTokenCountEstimator。
 */
@Component
public class SpringAiTokenCounter implements TokenCounterPort {

    private final TokenCountEstimator estimator = new JTokkitTokenCountEstimator();

    @Override
    public int count(String text) {
        return estimator.estimate(text == null ? "" : text);
    }
}
