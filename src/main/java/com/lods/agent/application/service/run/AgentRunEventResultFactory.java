package com.lods.agent.application.service.run;

import com.lods.agent.application.assembler.ApplicationAssembler;
import com.lods.agent.application.model.run.RunEventResult;
import com.lods.agent.application.port.AgentJsonCodecPort;
import com.lods.agent.domain.model.run.AgentRunEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 将持久化运行事件组装成带已解码载荷的应用层结果。
 */
@Component
@RequiredArgsConstructor
public class AgentRunEventResultFactory {

    private final ApplicationAssembler assembler;
    private final AgentJsonCodecPort codecPort;

    public RunEventResult create(AgentRunEvent event) {
        return assembler.toRunEventResult(event)
                .toBuilder()
                .data(codecPort.decode(event.getPayload()))
                .build();
    }
}
