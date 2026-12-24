package com.lods.agent.domain.exception;

import com.lods.types.error.ProjectErrorCode;

/**
 * Agent 模块集中错误码，所有中文业务错误均由此枚举提供。
 */
public enum AgentErrorCode implements ProjectErrorCode {
    PARAMETER_INVALID("AGENT_40001", "参数不合法：%s", 400),
    PRINCIPAL_MISSING("AGENT_40101", "缺少可信用户身份", 401),
    SESSION_NOT_FOUND("AGENT_40401", "会话不存在", 404),
    SESSION_FORBIDDEN("AGENT_40301", "无权访问该会话", 403),
    SESSION_CLOSED("AGENT_40901", "会话已关闭", 409),
    ACTIVE_RUN_EXISTS("AGENT_40902", "当前会话已有活动运行", 409),
    IDEMPOTENCY_CONFLICT("AGENT_40903", "相同幂等键对应了不同的请求内容", 409),
    RUN_NOT_FOUND("AGENT_40402", "运行不存在", 404),
    RUN_STATE_INVALID("AGENT_40904", "运行状态不允许当前操作", 409),
    MODEL_CALL_FAILED("AGENT_50201", "模型调用失败", 502),
    OUTPUT_TRUNCATED("AGENT_50202", "模型输出被截断", 502),
    CONTENT_FILTERED("AGENT_50203", "模型输出被内容策略过滤", 502),
    PROVIDER_STOP_REASON("AGENT_50204", "模型异常终止", 502),
    INTERNAL_ERROR("AGENT_50000", "Agent 服务内部错误", 500);

    private final String code;
    private final String message;
    private final int httpStatus;

    AgentErrorCode(String code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

    @Override
    public int httpStatus() {
        return httpStatus;
    }
}
