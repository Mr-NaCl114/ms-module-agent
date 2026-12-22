package com.lods.agent.domain.model.provider;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;

/**
 * Provider Key 传输信封算法。
 * 核心跳转：前端 Key 信封 -> Agent RSA 本地解密。
 */
public enum ProviderKeyAlgorithm {
    RSA_OAEP_SHA256("RSA-OAEP-SHA256");

    private final String code;

    ProviderKeyAlgorithm(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }

    @JsonCreator
    public static ProviderKeyAlgorithm fromCode(String value) {
        if (!RSA_OAEP_SHA256.code.equals(value)) {
            throw new AgentException(AgentErrorCode.PROVIDER_KEY_ALGORITHM_INVALID);
        }
        return RSA_OAEP_SHA256;
    }
}
