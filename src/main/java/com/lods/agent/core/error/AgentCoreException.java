package com.lods.agent.core.error;

import com.lods.types.error.ProjectException;

/**
 * Agent core 受控业务异常。
 * 核心跳转：core 策略校验 -> 应用层错误映射 -> 任务失败结局。
 */
public class AgentCoreException extends ProjectException {

    public AgentCoreException(AgentCoreErrorCode errorCode, Object... arguments) {
        super(errorCode, arguments);
    }

    public AgentCoreException(AgentCoreErrorCode errorCode, Throwable cause, Object... arguments) {
        super(errorCode, cause, arguments);
    }

    @Override
    public AgentCoreErrorCode getErrorCode() {
        return (AgentCoreErrorCode) super.getErrorCode();
    }
}
