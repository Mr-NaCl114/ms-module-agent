package com.lods.agent.application.support;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Agent 应用层统一 JSON 转换。
 * 核心跳转：Application Service -> {@link AgentJsonCodec} -> 持久化/快照字段。
 */
@Component
@RequiredArgsConstructor
public class AgentJsonCodec {

    private final ObjectMapper objectMapper;

    public String write(Object value, AgentErrorCode errorCode) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new AgentException(errorCode, ex);
        }
    }

    public <T> T read(String value, TypeReference<T> type, AgentErrorCode errorCode) {
        try {
            return objectMapper.readValue(value, type);
        } catch (Exception ex) {
            throw new AgentException(errorCode, ex);
        }
    }

    public <T> T read(String value, Class<T> type, AgentErrorCode errorCode) {
        try {
            return objectMapper.readValue(value, type);
        } catch (Exception ex) {
            throw new AgentException(errorCode, ex);
        }
    }
}
