package com.lods.agent.infrastructure.codec;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.application.model.run.RunEventPayload;
import com.lods.agent.application.port.AgentJsonCodecPort;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.types.error.ProjectException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 基于 Jackson 的事件载荷编解码适配器。
 */
@Component
@RequiredArgsConstructor
public class JacksonAgentJsonCodec implements AgentJsonCodecPort {

    private static final TypeReference<LinkedHashMap<String, Object>> MAP_TYPE =
            new TypeReference<>() {
            };

    private final ObjectMapper objectMapper;

    @Override
    public String encode(RunEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw ProjectException.of(AgentErrorCode.INTERNAL_ERROR, exception);
        }
    }

    @Override
    public Map<String, Object> decode(String json) {
        if (StringUtils.isBlank(json)) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, MAP_TYPE);
        } catch (JsonProcessingException exception) {
            throw ProjectException.of(AgentErrorCode.INTERNAL_ERROR, exception);
        }
    }
}
