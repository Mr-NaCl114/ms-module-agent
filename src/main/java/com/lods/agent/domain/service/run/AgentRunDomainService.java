package com.lods.agent.domain.service.run;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.domain.model.run.AgentRun;
import com.lods.agent.domain.model.run.AgentRunClaimCommand;
import com.lods.agent.domain.model.run.AgentRunTransitionCommand;
import com.lods.agent.domain.model.run.CreateAgentRunCommand;
import com.lods.agent.domain.port.AgentRunRepository;
import com.lods.agent.model.run.RunState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * 运行聚合领域规则，负责创建、领取、合法迁移和终态原因。
 */
@Service
@RequiredArgsConstructor
public class AgentRunDomainService {

    private final AgentRunRepository runRepository;

    public AgentRun create(CreateAgentRunCommand command) {
        Instant now = Instant.now();
        AgentRun run = AgentRun.builder()
                .id(UUID.randomUUID().toString())
                .sessionId(command.getSessionId())
                .turnId(command.getTurnId())
                .state(RunState.ACCEPTED)
                .lastEventSeq(0L)
                .version(0)
                .createdAt(now)
                .updatedAt(now)
                .build();
        return runRepository.insert(run);
    }

    public AgentRun requireById(String runId) {
        return runRepository.findById(runId)
                .orElseThrow(() -> new AgentException(AgentErrorCode.RUN_NOT_FOUND));
    }

    public void claim(AgentRunClaimCommand command) {
        if (!runRepository.claimAccepted(command)) {
            throw new AgentException(AgentErrorCode.RUN_STATE_INVALID);
        }
    }

    public void transition(AgentRunTransitionCommand command) {
        if (!isAllowed(command.getExpectedState(), command.getTargetState())) {
            throw new AgentException(AgentErrorCode.RUN_STATE_INVALID);
        }
        if (!runRepository.transition(command)) {
            throw new AgentException(AgentErrorCode.RUN_STATE_INVALID);
        }
    }

    private boolean isAllowed(RunState from, RunState to) {
        return switch (from) {
            case ACCEPTED -> to == RunState.PREPARING || to == RunState.FAILED || to == RunState.CANCELLED;
            case PREPARING -> to == RunState.RUNNING_MODEL || to == RunState.FAILED || to == RunState.INTERRUPTED;
            case RUNNING_MODEL -> to == RunState.RUNNING_TOOLS
                    || to == RunState.COMPLETED
                    || to == RunState.FAILED
                    || to == RunState.CANCELLED
                    || to == RunState.INTERRUPTED;
            case RUNNING_TOOLS -> to == RunState.RUNNING_MODEL
                    || to == RunState.FAILED
                    || to == RunState.CANCELLED
                    || to == RunState.INTERRUPTED;
            default -> false;
        };
    }
}
