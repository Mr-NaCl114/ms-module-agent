package com.lods.agent.application.service.run;

import com.lods.agent.application.assembler.ApplicationAssembler;
import com.lods.agent.application.model.run.AgentRunFinalizationCommand;
import com.lods.agent.application.model.run.AgentRunProgressCommand;
import com.lods.agent.application.model.run.AgentRunStartCommand;
import com.lods.agent.application.model.run.RunEventPayload;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import com.lods.agent.model.turn.TurnStatus;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 运行生命周期短事务集合，将状态、轮次、会话槽位和事件组合为原子提交。
 */
@Service
@RequiredArgsConstructor
public class AgentRunTransactionService {

    private final AgentRunDomainService runDomainService;
    private final AgentTurnDomainService turnDomainService;
    private final AgentSessionDomainService sessionDomainService;
    private final AgentRunEventMutationService eventMutationService;
    private final ApplicationAssembler assembler;

    @Transactional
    public RunEventResult start(AgentRunStartCommand command) {
        command.setExpectedRunState(RunState.PREPARING);
        command.setTargetRunState(RunState.RUNNING_MODEL);
        command.setTargetTurnStatus(TurnStatus.RUNNING);
        command.setEventType(RunEventType.RUN_STARTED);
        command.setEventPayload(new RunEventPayload());
        runDomainService.transition(assembler.toRunTransitionCommand(command));
        turnDomainService.updateStatus(assembler.toTurnStatusCommand(command));
        return eventMutationService.append(assembler.toRunStartedEventCommand(command));
    }

    @Transactional
    public RunEventResult progress(AgentRunProgressCommand command) {
        if (ObjectUtils.isNotEmpty(command.getTargetState())) {
            runDomainService.transition(assembler.toRunTransitionCommand(command));
        }
        return eventMutationService.append(command.getEvent());
    }

    @Transactional
    public RunEventResult finalizeRun(AgentRunFinalizationCommand command) {
        boolean completed = command.getTargetState() == RunState.COMPLETED;
        command.setTurnStatus(
                completed ? TurnStatus.COMPLETED : TurnStatus.FAILED);
        command.setEventType(
                completed ? RunEventType.RUN_COMPLETED : RunEventType.RUN_FAILED);
        command.setTransitionErrorMessage(
                StringUtils.left(command.getErrorMessage(), 2000));
        runDomainService.transition(assembler.toRunTransitionCommand(command));
        turnDomainService.updateStatus(assembler.toTurnStatusCommand(command));
        sessionDomainService.releaseRun(assembler.toReleaseAgentRunCommand(command));
        return eventMutationService.append(assembler.toRunFinishedEventCommand(command));
    }
}
