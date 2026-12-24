package com.lods.agent.infrastructure.codec;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.application.model.run.RunEventPayload;
import com.lods.agent.application.port.AgentJsonCodecPort;
import com.lods.agent.domain.exception.AgentErrorCode;
import com.lods.agent.domain.exception.AgentException;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 基于 Jackson 的事件载荷编解码适配器。
 */
@Component
public class JacksonAgentJsonCodec implements AgentJsonCodecPort {

    private static final TypeReference<LinkedHashMap<String, Object>> MAP_TYPE =
            new TypeReference<>() {
            };

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String encode(RunEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new AgentException(AgentErrorCode.INTERNAL_ERROR, exception);
        }
    }

    @Override
    public Map<String, Object> decode(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, MAP_TYPE);
        } catch (JsonProcessingException exception) {
            throw new AgentException(AgentErrorCode.INTERNAL_ERROR, exception);
        }
    }
}
