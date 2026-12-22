package com.lods.agent.core.error;

import com.lods.types.error.ProjectErrorCode;

/**
 * Agent core 内部错误码，与外部错误枚举通过稳定 code 映射。
 * 核心跳转：Agent 循环/上下文策略 -> AgentExecutionOutcome 或 {@link AgentCoreException}。
 */
public enum AgentCoreErrorCode implements ProjectErrorCode {

    RESUME_HANDLE_REQUIRED("AGENT_RESUME_HANDLE_REQUIRED", "恢复执行缺少暂停回复标识", 400),
    SESSION_ID_REQUIRED("AGENT_SESSION_ID_REQUIRED", "会话标识不能为空", 400),
    USER_INPUT_REQUIRED("AGENT_USER_INPUT_REQUIRED", "用户输入不能为空", 400),
    CALL_LIMITS_INVALID("AGENT_CALL_LIMITS_INVALID", "Agent 调用限制必须大于零", 400),
    CONTEXT_RATIOS_INVALID("AGENT_CONTEXT_RATIOS_INVALID", "上下文压缩比例必须位于 0 到 1 之间", 400),
    CONTEXT_RETAIN_INVALID("AGENT_CONTEXT_RETAIN_INVALID", "上下文保留预算必须小于压缩触发预算", 500),
    INPUT_BUDGET_INVALID("AGENT_INPUT_BUDGET_INVALID", "模型配置没有可用的输入预算", 500),
    APPROVAL_TOOL_UNKNOWN("AGENT_APPROVAL_TOOL_UNKNOWN", "审批决定包含未知工具调用", 400),
    APPROVAL_DUPLICATE_DECISION("AGENT_APPROVAL_DUPLICATE_DECISION", "每个工具调用只能有一项审批决定", 400),
    APPROVAL_DECISIONS_INCOMPLETE("AGENT_APPROVAL_DECISIONS_INCOMPLETE", "审批决定必须覆盖当前工具批次", 400),
    CONTEXT_OVERFLOW("AGENT_CONTEXT_OVERFLOW", "当前轮超过模型上下文预算", 422),
    LIMIT_EXCEEDED("AGENT_LIMIT_EXCEEDED", "Agent 调用次数超过上限", 429),
    MODEL_LENGTH_LIMIT("AGENT_MODEL_LENGTH_LIMIT", "模型输出达到长度上限", 422),
    MODEL_CONTENT_FILTERED("AGENT_MODEL_CONTENT_FILTERED", "模型输出被内容策略过滤", 422),
    UNRESOLVED_TOOL_CALL("AGENT_UNRESOLVED_TOOL_CALL", "模型结束前仍有未解决的工具调用", 424),
    MODEL_UNKNOWN_FINISH_REASON("AGENT_MODEL_UNKNOWN_FINISH_REASON", "模型返回未知结束原因", 424);

    private final String code;
    private final String message;
    private final int httpStatus;

    AgentCoreErrorCode(String code, String message, int httpStatus) {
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
