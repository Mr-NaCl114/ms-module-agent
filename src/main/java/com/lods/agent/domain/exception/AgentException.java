package com.lods.agent.domain.exception;

import com.lods.types.error.ProjectException;

/**
 * Agent 领域异常，统一承载受控错误码。
 */
public class AgentException extends ProjectException {

    public AgentException(AgentErrorCode errorCode, Object... arguments) {
        super(errorCode, arguments);
    }

    public AgentException(AgentErrorCode errorCode, Throwable cause, Object... arguments) {
        super(errorCode, cause, arguments);
    }
}
