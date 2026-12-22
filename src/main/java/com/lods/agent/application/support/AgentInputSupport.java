package com.lods.agent.application.support;

import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import com.lods.util.DigestUtil;

/**
 * Agent 输入幂等键校验与摘要。
 * 核心跳转：Turn/Approval Service -> {@link AgentInputSupport}。
 */
public final class AgentInputSupport {

    private AgentInputSupport() {
    }

    public static void requireIdempotencyKey(String value) {
        if (value == null || value.isBlank() || value.length() > 128) {
            throw new AgentException(AgentErrorCode.IDEMPOTENCY_KEY_REQUIRED);
        }
    }

    public static String hash(String value) {
        return DigestUtil.sha256Hex(value);
    }
}
