package com.lods.agent.application.service.session;

import com.lods.agent.application.assembler.ApplicationAssembler;
import com.lods.agent.application.model.run.AgentDefinitionResult;
import com.lods.agent.application.model.session.CreateSessionCommand;
import com.lods.agent.application.model.session.SessionResult;
import com.lods.agent.application.port.AgentDefinitionPort;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 会话用例编排服务，只负责加载定义并委托领域服务创建会话。
 */
@Service
@RequiredArgsConstructor
public class AgentSessionApplicationService {

    private final AgentSessionDomainService sessionDomainService;
    private final AgentDefinitionPort definitionPort;
    private final ApplicationAssembler assembler;

    public SessionResult create(CreateSessionCommand command) {
        String agentCode = command.getAgentCode();
        if (agentCode == null || agentCode.isBlank()) {
            AgentDefinitionResult definition = definitionPort.resolve(null);
            agentCode = definition.getAgentCode();
        }
        CreateSessionCommand normalized = command.toBuilder().agentCode(agentCode).build();
        return assembler.toSessionResult(
                sessionDomainService.create(assembler.toCreateSessionCommand(normalized)));
    }
}
