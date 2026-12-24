package com.lods.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.support.ScriptedChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
@Import(AgentApplicationTests.ScriptedModelConfiguration.class)
class AgentApplicationTests {

    private static final ObjectMapper JSON = new ObjectMapper();

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("ms_agent")
            .withUsername("agent")
            .withPassword("agent");

    @LocalServerPort
    private int port;

    @Autowired
    private SessionService sessionService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.ai.openai.api-key", () -> "test-key");
    }

    @Test
    void contextLoads() {
    }

    @Test
    void toolLoopStreamsSseAndPersistsSessionMemory() throws Exception {
        JsonNode sessionEnvelope = postJson(
                "/api/ai/sessions",
                "{\"agentCode\":\"math-assistant\"}",
                "41",
                null);
        String sessionId = sessionEnvelope.path("data").path("id").asText();
        assertThat(sessionId).isNotBlank();

        JsonNode accepted = postJson(
                "/api/ai/sessions/" + sessionId + "/turns",
                "{\"content\":\"请调用工具回显 hello\"}",
                "41",
                "integration-idem-1");
        String runId = accepted.path("data").path("runId").asText();
        String eventsUrl = accepted.path("data").path("eventsUrl").asText();
        assertThat(runId).isNotBlank();
        assertThat(eventsUrl).isEqualTo("/api/ai/runs/" + runId + "/events");

        HttpRequest streamRequest = HttpRequest.newBuilder(uri(eventsUrl + "?afterSeq=0"))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "text/event-stream")
                .header("X-MS-User-Id", "41")
                .GET()
                .build();
        HttpResponse<String> streamResponse =
                httpClient.send(streamRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(streamResponse.statusCode()).isEqualTo(200);
        assertThat(streamResponse.body())
                .contains("RUN_STARTED")
                .contains("MODEL_CALL_STARTED")
                .contains("TOOL_STARTED")
                .contains("TOOL_COMPLETED")
                .contains("MODEL_TEXT_DELTA")
                .contains("工具返回：hello")
                .contains("RUN_COMPLETED");

        JsonNode run = getJson("/api/ai/runs/" + runId, "41");
        assertThat(run.path("data").path("state").asText()).isEqualTo("COMPLETED");
        assertThat(sessionService.getActiveMessages(sessionId)).hasSizeGreaterThanOrEqualTo(4);

        JsonNode duplicate = postJson(
                "/api/ai/sessions/" + sessionId + "/turns",
                "{\"content\":\"请调用工具回显 hello\"}",
                "41",
                "integration-idem-1");
        assertThat(duplicate.path("data").path("runId").asText()).isEqualTo(runId);

        HttpResponse<String> conflict = postRawJson(
                "/api/ai/sessions/" + sessionId + "/turns",
                "{\"content\":\"不同内容\"}",
                "41",
                "integration-idem-1");
        assertThat(conflict.statusCode()).isEqualTo(409);
        assertThat(JSON.readTree(conflict.body()).path("code").asText()).isEqualTo("AGENT_40903");
    }

    private JsonNode postJson(
            String path,
            String body,
            String userId,
            String idempotencyKey) throws Exception {
        HttpResponse<String> response = postRawJson(path, body, userId, idempotencyKey);
        assertThat(response.statusCode()).isBetween(200, 299);
        return JSON.readTree(response.body());
    }

    private HttpResponse<String> postRawJson(
            String path,
            String body,
            String userId,
            String idempotencyKey) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (userId != null) {
            builder.header("X-MS-User-Id", userId);
        }
        if (idempotencyKey != null) {
            builder.header("Idempotency-Key", idempotencyKey);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode getJson(String path, String userId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .timeout(Duration.ofSeconds(10))
                .header("X-MS-User-Id", userId)
                .GET()
                .build();
        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        return JSON.readTree(response.body());
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ScriptedModelConfiguration {

        @Bean
        @Primary
        ChatModel scriptedChatModel() {
            return new ScriptedChatModel();
        }
    }
}
