package com.lods.agent.domain.exception;

import com.lods.types.error.ProjectException;

/**
 * Agent 模块受控业务异常。
 * 核心跳转：{@link AgentErrorCode} -> HTTP 错误响应或持久化错误码。
 */
public class AgentException extends ProjectException {

    public AgentException(AgentErrorCode errorCode, Object... arguments) {
        super(errorCode, arguments);
    }

    public AgentException(AgentErrorCode errorCode, Throwable cause, Object... arguments) {
        super(errorCode, cause, arguments);
    }

    @Override
    public AgentErrorCode getErrorCode() {
        return (AgentErrorCode) super.getErrorCode();
    }
}
