package com.lods.agent.interfaces;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.agent.interfaces.model.auth.GatewayPrincipal;
import org.springframework.stereotype.Component;

@Component
public class GatewayPrincipalResolver {

    public GatewayPrincipal resolve(String userId,
                                    String subjectType,
                                    String roleCode,
                                    String permissionVersion,
                                    String requestId) {
        if (userId == null || userId.isBlank()) {
            throw new AgentException(AgentErrorCode.GATEWAY_CONTEXT_REQUIRED);
        }
        try {
            return new GatewayPrincipal(
                    Long.valueOf(userId),
                    subjectType,
                    roleCode,
                    permissionVersion == null ? 0 : Integer.valueOf(permissionVersion),
                    requestId);
        } catch (NumberFormatException ex) {
            throw new AgentException(AgentErrorCode.GATEWAY_CONTEXT_INVALID, ex);
        }
    }
}
