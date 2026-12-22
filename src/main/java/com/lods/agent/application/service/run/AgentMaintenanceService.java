package com.lods.agent.application.service.run;

import com.lods.agent.application.port.AgentRuntimePort;
import com.lods.agent.application.model.runtime.AgentRuntimeSettings;
import com.lods.agent.application.port.AgentSessionMemoryPort;
import com.lods.agent.domain.model.approval.AgentApproval;
import com.lods.agent.application.service.approval.ApprovalService;
import com.lods.agent.domain.service.approval.AgentApprovalDomainService;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.run.AgentRunEventDomainService;
import com.lods.agent.domain.model.run.RunHeartbeatCommand;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * 任务租约心跳、过期恢复、审批过期和保留窗口清理。
 * 核心跳转：调度器 -> {@link AgentMaintenanceService} -> 领域服务/{@link AgentRunFinalizationService}。
 */
@Service
@RequiredArgsConstructor
public class AgentMaintenanceService {

    private final AgentRunDomainService runDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentRunEventDomainService runEventDomainService;
    private final AgentApprovalDomainService approvalDomainService;
    private final AgentRunFinalizationService finalizationService;
    private final ApprovalService approvalService;
    private final AgentSessionMemoryPort sessionMemoryPort;
    private final AgentRuntimePort runtimePort;
    private final Clock clock;

    @Scheduled(fixedDelayString = "${ms.agent.heartbeat-interval:15s}")
    public void heartbeatOwnedRuns() {
        AgentRuntimeSettings settings = runtimePort.settings();
        LocalDateTime now = LocalDateTime.now(clock);
        runDomainService.heartbeat(new RunHeartbeatCommand(
                runtimePort.instanceId(), now.plus(settings.getLeaseDuration()), now));
    }

    @Scheduled(initialDelayString = "5s", fixedDelayString = "30s")
    public void recoverExpiredRuns() {
        LocalDateTime now = LocalDateTime.now(clock);
        for (String runId : runDomainService.expiredRunIds(now)) {
            finalizationService.interrupt(runId);
        }
    }

    @Scheduled(initialDelayString = "15s", fixedDelayString = "1m")
    public void expireApprovals() {
        List<AgentApproval> expired = approvalDomainService.findPendingExpired(LocalDateTime.now(clock));
        for (AgentApproval approval : expired) {
            approvalService.expireApproval(approval.getId());
        }
    }

    @Scheduled(initialDelayString = "20s", fixedDelayString = "1h")
    public void cleanRetentionWindows() {
        AgentRuntimeSettings settings = runtimePort.settings();
        LocalDateTime now = LocalDateTime.now(clock);
        sessionMemoryPort.deleteExpiredSessions(now.toInstant(ZoneOffset.UTC));
        runEventDomainService.deleteOlderThan(now.minus(settings.getRunEventRetention()));
        sessionDomainService.expireActiveSessions(now);
    }
}
