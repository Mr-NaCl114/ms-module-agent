package com.lods.agent.application.service.approval;

import com.lods.agent.application.model.approval.ResolveApprovalCommand;
import com.lods.agent.application.model.approval.ResumeAcceptanceResult;

import com.lods.agent.application.model.run.AgentExecutionResumeCommand;
import com.lods.agent.application.service.run.AgentRunDispatcher;
import com.lods.agent.application.model.run.RunResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 审批决策用例的完整编排：保存决定并在需要时派发恢复执行。
 */
@Service
@RequiredArgsConstructor
public class ApprovalResolutionService {
    private final ApprovalService approvalService;
    private final AgentRunDispatcher runDispatcher;

    @Transactional
    public RunResult resolve(ResolveApprovalCommand command) {
        ResumeAcceptanceResult acceptance = approvalService.resolve(command);
        if (acceptance.isResumeRequired()) {
            runDispatcher.dispatchResume(new AgentExecutionResumeCommand(
                    acceptance.getRun().getId(),
                    acceptance.getDecisions(),
                    acceptance.getProviderCredential(),
                    acceptance.getIdempotencyKey(),
                    acceptance.getPausedSessionEventId()));
        }
        return acceptance.getRun();
    }
}
