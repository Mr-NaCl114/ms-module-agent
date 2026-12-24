package com.lods.agent.application.service.run;

import com.lods.agent.application.assembler.ApplicationAssembler;
import com.lods.agent.application.model.run.RunQuery;
import com.lods.agent.application.model.run.RunResult;
import com.lods.agent.application.support.AgentUrls;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.session.AgentSessionQuery;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 运行状态查询服务，先校验会话归属再返回运行快照。
 */
@Service
@RequiredArgsConstructor
public class AgentRunQueryService {

    private final AgentRunDomainService runDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final ApplicationAssembler assembler;

    public RunResult get(RunQuery query) {
        AgentRun run = runDomainService.requireById(query.getRunId());
        sessionDomainService.requireOwned(AgentSessionQuery.builder()
                .sessionId(run.getSessionId())
                .ownerUserId(query.getOwnerUserId())
                .build());
        return assembler.toRunResult(run)
                .toBuilder()
                .eventsUrl(AgentUrls.eventsUrl(run.getId()))
                .build();
    }
}
