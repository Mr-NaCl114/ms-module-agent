package com.lods.agent.infrastructure.executor;

import com.lods.agent.application.port.AgentRunDispatcherPort;
import com.lods.agent.application.service.run.AgentRunExecutor;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

/**
 * 将已提交事务的 Run 投递给受管后台线程池。
 */
@Component
@RequiredArgsConstructor
public class ExecutorAgentRunDispatcher implements AgentRunDispatcherPort {

    private static final Logger log = LoggerFactory.getLogger(ExecutorAgentRunDispatcher.class);

    private final TaskExecutor taskExecutor;
    private final AgentRunExecutor runExecutor;

    @Override
    public void dispatch(String runId) {
        try {
            taskExecutor.execute(() -> runExecutor.execute(runId));
        } catch (RuntimeException exception) {
            log.warn("Agent run {} was left ACCEPTED because dispatch failed", runId, exception);
        }
    }
}
