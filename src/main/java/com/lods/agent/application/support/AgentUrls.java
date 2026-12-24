package com.lods.agent.application.support;

/**
 * Agent 对外事件流地址的统一格式。
 */
public final class AgentUrls {

    private AgentUrls() {
    }

    public static String eventsUrl(String runId) {
        return "/api/ai/runs/" + runId + "/events";
    }
}
