package com.lods.agent.application.service.run;

import com.lods.agent.application.model.run.AppendRunEventCommand;
import com.lods.agent.application.model.run.RunEventPayload;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.port.AgentJsonCodecPort;
import com.lods.agent.domain.model.run.AgentRunEvent;
import com.lods.agent.domain.model.run.AppendAgentRunEventCommand;
import com.lods.agent.domain.service.run.AgentRunEventDomainService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/**
 * 运行事件写事务，负责序号分配、事件落库和运行序号更新的原子提交。
 */
@Service
@RequiredArgsConstructor
public class  AgentRunEventMutationService {

    private final AgentRunEventDomainService eventDomainService;
    private final AgentJsonCodecPort codecPort;
    private final AgentRunEventResultFactory resultFactory;
    private final Clock clock;

    @Transactional
    public RunEventResult append(AppendRunEventCommand command) {
        RunEventPayload payload = ObjectUtils.isEmpty(command.getPayload())
                ? new RunEventPayload()
                : command.getPayload();
        AgentRunEvent event = eventDomainService.append(AppendAgentRunEventCommand.builder()
                .runId(command.getRunId())
                .seq(command.getSeq())
                .type(command.getType())
                .payload(codecPort.encode(payload))
                .occurredAt(ObjectUtils.isEmpty(command.getOccurredAt())
                        ? clock.instant()
                        : command.getOccurredAt())
                .build());
        return resultFactory.create(event);
    }
}
