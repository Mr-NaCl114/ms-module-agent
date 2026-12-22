package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;

import com.lods.agent.application.assembler.RunAssembler;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.model.run.RunOwnershipQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * 任务详情、取消和归属校验查询。
 * 核心跳转：Run Controller -> {@link AgentRunQueryService} -> {@link AgentRunDomainService}。
 */
@Service
@RequiredArgsConstructor
public class AgentRunQueryService {

    private final AgentRunDomainService runDomainService;
    private final AgentRunFinalizationService finalizationService;
    private final RunAssembler runAssembler;
    private final Clock clock;

    public RunResult get(RunQuery query) {
        return requireOwned(query);
    }

    public RunResult cancel(RunQuery query) {
        requireOwned(query);
        finalizationService.cancel(query.getRunId());
        return runAssembler.toResult(runDomainService.findById(query.getRunId()));
    }

    public RunResult requireOwned(RunQuery query) {
        return runAssembler.toResult(runDomainService.requireOwned(new RunOwnershipQuery(
                query.getUserId(), query.getRunId(), LocalDateTime.now(clock))));
    }
}
