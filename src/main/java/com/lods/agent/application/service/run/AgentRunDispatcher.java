package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.AgentExecutionResumeCommand;
import com.lods.agent.application.model.run.AgentExecutionStartCommand;
import com.lods.agent.application.model.run.FailAgentRunCommand;

import com.lods.agent.core.model.engine.AgentExecutionKind;
import com.lods.agent.domain.exception.AgentErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/**
 * 异步任务派发与执行容量拒绝处理。
 * 核心跳转：Turn/Approval Controller -> {@link AgentRunDispatcher} -> {@link AgentExecutionOrchestrator}。
 */
@Service
public class AgentRunDispatcher {

    private final Executor executor;
    private final AgentExecutionOrchestrator orchestrator;
    private final AgentRunFinalizationService finalizationService;

    public AgentRunDispatcher(@Qualifier("agentTaskExecutor") Executor executor,
                            AgentExecutionOrchestrator orchestrator,
                            AgentRunFinalizationService finalizationService) {
        this.executor = executor;
        this.orchestrator = orchestrator;
        this.finalizationService = finalizationService;
    }

    public void dispatch(AgentExecutionStartCommand command) {
        try {
            executor.execute(() -> orchestrator.execute(command));
        } catch (RejectedExecutionException ex) {
            finalizationService.fail(new FailAgentRunCommand(
                    command.getRunId(), AgentExecutionKind.FAILED,
                    AgentErrorCode.EXECUTOR_BUSY, 0, 0));
        }
    }

    public void dispatchResume(AgentExecutionResumeCommand command) {
        try {
            executor.execute(() -> orchestrator.resume(command));
        } catch (RejectedExecutionException ex) {
            finalizationService.fail(new FailAgentRunCommand(
                    command.getRunId(), AgentExecutionKind.FAILED, AgentErrorCode.EXECUTOR_BUSY,
                    0, command.getDecisions().size()));
        }
    }
}
