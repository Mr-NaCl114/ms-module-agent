package com.lods.agent.application.service.turn;

import com.lods.agent.application.model.run.AgentRunFinalizationCommand;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.model.turn.AcceptTurnCommand;
import com.lods.agent.application.model.turn.TurnAcceptedResult;
import com.lods.agent.application.port.AgentRunDispatcherPort;
import com.lods.agent.application.service.run.AgentRunEventApplicationService;
import com.lods.agent.application.service.run.AgentRunTransactionService;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.model.run.RunState;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * 轮次接纳用例编排：提交事务后在事务外投递运行，并对投递失败执行补偿收口。
 */
@Service
@RequiredArgsConstructor
public class AgentTurnApplicationService {

    private final AgentTurnTransactionService transactionService;
    private final AgentRunDispatcherPort dispatcherPort;
    private final AgentRunTransactionService runTransactionService;
    private final AgentRunEventApplicationService eventService;
    private final Clock clock;

    public TurnAcceptedResult accept(AcceptTurnCommand command) {
        TurnAcceptedResult result = transactionService.accept(command);
        if (!result.isDispatchRequired()) {
            return result;
        }
        try {
            dispatcherPort.dispatch(result.getRunId());
        } catch (RuntimeException exception) {
            RunEventResult failure = runTransactionService.finalizeRun(
                    AgentRunFinalizationCommand.builder()
                            .runId(result.getRunId())
                            .turnId(result.getTurnId())
                            .sessionId(result.getSessionId())
                            .expectedState(RunState.ACCEPTED)
                            .targetState(RunState.FAILED)
                            .errorCode(AgentErrorCode.INTERNAL_ERROR.code())
                            .errorMessage(StringUtils.left(
                                    StringUtils.defaultString(
                                            exception.getMessage(),
                                            "运行投递失败"),
                                    2000))
                            .occurredAt(clock.instant())
                            .build());
            eventService.publish(failure);
        }
        return result;
    }
}
