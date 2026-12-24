package com.lods.agent.application.port;

import com.lods.agent.application.model.run.RunEventPayload;

import java.util.Map;

/**
 * 事件载荷编解码端口，防止应用层直接依赖具体 JSON 库。
 */
public interface AgentJsonCodecPort {

    String encode(RunEventPayload payload);

    Map<String, Object> decode(String json);
}
