package com.lods.agent.application.service.turn;

import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;

import com.lods.agent.application.assembler.TurnAssembler;
import com.lods.agent.application.support.AgentInputSupport;
import com.lods.agent.application.port.AgentRuntimePort;
import com.lods.agent.application.model.run.AgentExecutionStartCommand;
import com.lods.agent.application.service.run.AgentRunDispatcher;
import com.lods.agent.domain.model.run.RunState;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.domain.model.turn.AcceptedTurnResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户轮次与任务创建、幂等校验和活动任务占用。
 * 核心跳转：Session Controller -> {@link AgentTurnService} -> Turn/Run 领域服务。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnService {

    private final AgentTurnDomainService turnDomainService;
    private final TurnAssembler turnAssembler;
    private final AgentRunDispatcher runDispatcher;
    private final AgentRuntimePort runtimePort;
    private final Clock clock;

    @Transactional
    public TurnAcceptedResult accept(AcceptTurnCommand command) {
        AgentInputSupport.requireIdempotencyKey(command.getIdempotencyKey());
        LocalDateTime now = LocalDateTime.now(clock);
        command.setRequestHash(AgentInputSupport.hash(command.getContent()));
        command.setTurnId(UUID.randomUUID().toString());
        command.setRunId(UUID.randomUUID().toString());
        command.setOwnerInstance(runtimePort.instanceId());
        command.setNow(now);
        command.setDeadline(now.plus(runtimePort.settings().getRunDeadline()));
        command.setLeaseDuration(runtimePort.settings().getLeaseDuration());
        AcceptedTurnResult accepted = turnDomainService.accept(turnAssembler.toCommand(command));
        if (accepted.isCreated() || accepted.getStatus() == RunState.ACCEPTED) {
            runDispatcher.dispatch(new AgentExecutionStartCommand(
                    accepted.getRunId(), command.getProviderCredential()));
        }
        return turnAssembler.toResult(accepted);
    }

}
