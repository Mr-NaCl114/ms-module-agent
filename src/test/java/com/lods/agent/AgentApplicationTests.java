package com.lods.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lods.agent.application.model.run.AgentRunFinalizationCommand;
import com.lods.agent.application.model.run.AgentRunStartCommand;
import com.lods.agent.application.service.run.AgentRunTransactionService;
import com.lods.agent.domain.model.run.*;
import com.lods.agent.domain.model.session.ActivateAgentRunCommand;
import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.session.CreateAgentSessionCommand;
import com.lods.agent.domain.model.turn.AgentTurn;
import com.lods.agent.domain.model.turn.AssignAgentTurnRunCommand;
import com.lods.agent.domain.model.turn.CreateAgentTurnCommand;
import com.lods.agent.domain.service.run.AgentRunDomainService;
import com.lods.agent.domain.service.run.AgentRunEventDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.service.turn.AgentTurnDomainService;
import com.lods.agent.model.run.RunEventType;
import com.lods.agent.model.run.RunState;
import com.lods.agent.support.ScriptedChatModel;
import com.lods.agent.support.TestEchoTool;
import com.lods.beans.tool.FunctionToolRegistrar;
import com.lods.types.error.ProjectException;
import org.flywaydb.core.Flyway;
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
import org.springframework.jdbc.core.JdbcTemplate;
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
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
@Import(AgentApplicationTests.ScriptedModelConfiguration.class)
class AgentApplicationTests {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern SNOWFLAKE_ID = Pattern.compile("\\d{18}");
    private static final String OWNER_USER_ID = "100000000000000041";
    private static final long OWNER_USER_ID_VALUE = 100000000000000041L;

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("ms_agent")
            .withUsername("agent")
            .withPassword("agent");

    @LocalServerPort
    private int port;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Flyway flyway;

    @Autowired
    private FunctionToolRegistrar functionToolRegistrar;

    @Autowired
    private AgentSessionDomainService sessionDomainService;

    @Autowired
    private AgentTurnDomainService turnDomainService;

    @Autowired
    private AgentRunDomainService runDomainService;

    @Autowired
    private AgentRunEventDomainService runEventDomainService;

    @Autowired
    private AgentRunTransactionService runTransactionService;

    @Autowired
    private Clock clock;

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
        assertThat(functionToolRegistrar.getToolCallbacks())
                .extracting(callback -> callback.getToolDefinition().name())
                .containsExactly(TestEchoTool.TOOL_NAME);

        String retryKey = "gateway-owned-retry";
        JsonNode sessionEnvelope = postJson(
                "/api/ai/sessions",
                "{\"agentCode\":\"math-assistant\"}",
                OWNER_USER_ID,
                Map.of("Idempotency-Key", retryKey));
        JsonNode sessionData = sessionEnvelope.path("data");
        String sessionId = sessionData.path("id").asText();
        assertSnowflakeId(sessionId);
        assertThat(sessionData.path("ownerUserId").isTextual()).isTrue();
        assertThat(sessionData.path("ownerUserId").asText()).isEqualTo(OWNER_USER_ID);

        JsonNode accepted = postJson(
                "/api/ai/sessions/" + sessionId + "/turns",
                "{\"content\":\"请调用工具回显 hello\"}",
                OWNER_USER_ID,
                Map.of("Idempotency-Key", retryKey));
        String turnId = accepted.path("data").path("turnId").asText();
        String runId = accepted.path("data").path("runId").asText();
        String eventsUrl = accepted.path("data").path("eventsUrl").asText();
        assertSnowflakeId(turnId);
        assertSnowflakeId(runId);
        assertThat(eventsUrl).isEqualTo("/api/ai/runs/" + runId + "/events");

        HttpResponse<String> streamResponse =
                streamEvents(eventsUrl, OWNER_USER_ID, "0");
        assertThat(streamResponse.statusCode()).isEqualTo(200);
        assertThat(streamResponse.body())
                .contains("RUN_STARTED")
                .contains("MODEL_CALL_STARTED")
                .contains("TOOL_STARTED")
                .contains("TOOL_COMPLETED")
                .contains(TestEchoTool.TOOL_NAME)
                .contains("MODEL_TEXT_DELTA")
                .contains("工具返回：hello")
                .contains("RUN_COMPLETED")
                .doesNotContain("\"eventId\"")
                .doesNotContain("\"occurredAt\"");
        List<String> eventIds = streamResponse.body().lines()
                .filter(line -> line.startsWith("id:"))
                .map(line -> line.substring(3).trim())
                .toList();
        assertThat(eventIds)
                .isNotEmpty()
                .doesNotHaveDuplicates()
                .allMatch(id -> id.matches("\\d+"));

        JsonNode run = getJson("/api/ai/runs/" + runId, OWNER_USER_ID);
        assertThat(run.path("data").path("state").asText()).isEqualTo("COMPLETED");
        assertThat(sessionService.getActiveMessages(sessionId)).hasSizeGreaterThanOrEqualTo(4);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT state FROM ms_agent_run WHERE id = ?",
                String.class,
                runId)).isEqualTo("COMPLETED");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM ms_agent_turn WHERE id = ?",
                String.class,
                turnId)).isEqualTo("COMPLETED");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT active_run_id FROM ms_agent_session WHERE id = ?",
                String.class,
                sessionId)).isNull();
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE()
                   AND TABLE_NAME IN (
                       'ms_agent_session',
                       'ms_agent_turn',
                       'ms_agent_run',
                       'ms_agent_run_event'
                   )
                   AND DATA_TYPE = 'datetime'
                   AND DATETIME_PRECISION = 0
                """, Integer.class)).isEqualTo(10);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ms_agent_run_event WHERE run_id = ?",
                Long.class,
                runId)).isPositive();
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM ms_agent_run_event
                 WHERE run_id = ?
                   AND type = 'MODEL_TEXT_DELTA'
                """, Long.class, runId)).isEqualTo(1L);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT MIN(seq) FROM ms_agent_run_event WHERE run_id = ?",
                Long.class,
                runId)).isEqualTo(1L);

        HttpResponse<String> retried = postRawJson(
                "/api/ai/sessions/" + sessionId + "/turns",
                "{\"content\":\"请调用工具回显 hello\"}",
                Map.of(
                        "X-MS-User-Id", OWNER_USER_ID,
                        "Idempotency-Key", retryKey));
        assertThat(retried.statusCode()).isEqualTo(202);
        JsonNode retriedData = JSON.readTree(retried.body()).path("data");
        String secondRunId = retriedData.path("runId").asText();
        assertSnowflakeId(retriedData.path("turnId").asText());
        assertSnowflakeId(secondRunId);
        assertThat(secondRunId).isNotEqualTo(runId);
        assertThat(retriedData.path("eventsUrl").asText())
                .isEqualTo("/api/ai/runs/" + secondRunId + "/events");

        HttpResponse<String> secondStream =
                streamEvents(retriedData.path("eventsUrl").asText(), OWNER_USER_ID, "0");
        assertThat(secondStream.statusCode()).isEqualTo(200);
        assertThat(secondStream.body()).contains("RUN_COMPLETED");
    }

    @Test
    void gatewayHeadersAreRequiredWithoutLocalCursorFallback() throws Exception {
        HttpResponse<String> missingUser = postRawJson(
                "/api/ai/sessions",
                "{\"agentCode\":\"math-assistant\"}",
                Map.of());
        assertThat(missingUser.statusCode()).isEqualTo(400);

        HttpResponse<String> invalidUser = postRawJson(
                "/api/ai/sessions",
                "{\"agentCode\":\"math-assistant\"}",
                Map.of("X-MS-User-Id", "not-a-long"));
        assertThat(invalidUser.statusCode()).isEqualTo(400);

        HttpResponse<String> missingTurnUser = postRawJson(
                "/api/ai/sessions/missing/turns",
                "{\"content\":\"hello\"}",
                Map.of());
        assertThat(missingTurnUser.statusCode()).isEqualTo(400);

        HttpResponse<String> missingRunUser = getRaw(
                "/api/ai/runs/missing",
                Map.of());
        assertThat(missingRunUser.statusCode()).isEqualTo(400);

        HttpResponse<String> missingCursor = getRaw(
                "/api/ai/runs/missing/events?afterSeq=0",
                Map.of(
                        "X-MS-User-Id", OWNER_USER_ID,
                        "Last-Event-ID", "0",
                        "Accept", "text/event-stream"));
        assertThat(missingCursor.statusCode()).isEqualTo(400);

        HttpResponse<String> invalidCursor = getRaw(
                "/api/ai/runs/missing/events",
                Map.of(
                        "X-MS-User-Id", OWNER_USER_ID,
                        "X-MS-After-Seq", "not-a-long",
                        "Accept", "text/event-stream"));
        assertThat(invalidCursor.statusCode()).isEqualTo(400);
    }

    @Test
    void freshMigrationsPreserveUuidCompatibilityAndGenerateSnowflakeIds() {
        List<String> appliedVersions = List.of(flyway.info().applied()).stream()
                .map(info -> info.getVersion().getVersion())
                .toList();
        assertThat(appliedVersions).containsExactly("1", "2", "3", "4");

        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE()
                   AND TABLE_NAME = 'ms_agent_run_event'
                   AND COLUMN_NAME = 'event_id'
                """, Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM information_schema.STATISTICS
                 WHERE TABLE_SCHEMA = DATABASE()
                   AND TABLE_NAME = 'ms_agent_run_event'
                   AND INDEX_NAME = 'uk_agent_event_id'
                """, Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE()
                   AND TABLE_NAME = 'ms_agent_turn'
                   AND COLUMN_NAME IN ('idempotency_key', 'request_hash')
                """, Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM information_schema.STATISTICS
                 WHERE TABLE_SCHEMA = DATABASE()
                   AND TABLE_NAME = 'ms_agent_turn'
                   AND INDEX_NAME = 'uk_agent_turn_idempotency'
                """, Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE()
                   AND DATA_TYPE = 'varchar'
                   AND CHARACTER_MAXIMUM_LENGTH = 64
                   AND (
                       (TABLE_NAME = 'ms_agent_session' AND COLUMN_NAME = 'id')
                       OR (TABLE_NAME = 'ms_agent_turn' AND COLUMN_NAME = 'id')
                       OR (TABLE_NAME = 'ms_agent_run' AND COLUMN_NAME = 'id')
                   )
                """, Integer.class)).isEqualTo(3);

        Instant now = clock.instant();
        AgentSession generatedSession = sessionDomainService.create(
                CreateAgentSessionCommand.builder()
                        .ownerUserId(OWNER_USER_ID_VALUE + 1L)
                        .agentCode("math-assistant")
                        .build());
        AgentTurn generatedTurn = turnDomainService.create(
                CreateAgentTurnCommand.builder()
                        .sessionId(generatedSession.getId())
                        .content("snowflake")
                        .build());
        AgentRun generatedRun = runDomainService.create(
                CreateAgentRunCommand.builder()
                        .sessionId(generatedSession.getId())
                        .turnId(generatedTurn.getId())
                        .build());
        AgentRunEvent generatedEvent = runEventDomainService.append(
                AppendAgentRunEventCommand.builder()
                        .runId(generatedRun.getId())
                        .type(RunEventType.RUN_STARTED)
                        .payload("{}")
                        .occurredAt(now)
                        .build());

        assertSnowflakeId(generatedSession.getId());
        assertSnowflakeId(generatedTurn.getId());
        assertSnowflakeId(generatedRun.getId());
        assertThat(generatedEvent.getSeq()).isEqualTo(1L);
        Map<String, Object> technicalKey = jdbcTemplate.queryForMap(
                "SELECT id, seq FROM ms_agent_run_event WHERE run_id = ?",
                generatedRun.getId());
        assertThat(((Number) technicalKey.get("id")).longValue()).isPositive();
        assertThat(((Number) technicalKey.get("seq")).longValue()).isEqualTo(1L);

        String legacySessionId = UUID.randomUUID().toString();
        String legacyTurnId = UUID.randomUUID().toString();
        String legacyRunId = UUID.randomUUID().toString();
        jdbcTemplate.update("""
                INSERT INTO ms_agent_session (
                    id, owner_user_id, agent_code, status, active_run_id,
                    version, created_at, updated_at, closed_at
                ) VALUES (?, ?, 'math-assistant', 'CLOSED', NULL, 0,
                          CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, legacySessionId, OWNER_USER_ID_VALUE + 2L);
        jdbcTemplate.update("""
                INSERT INTO ms_agent_turn (
                    id, session_id, content, status, run_id, response_text,
                    error_code, created_at, finished_at, version
                ) VALUES (?, ?, 'legacy-uuid', 'COMPLETED', NULL, 'done', NULL,
                          CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
                """, legacyTurnId, legacySessionId);
        jdbcTemplate.update("""
                INSERT INTO ms_agent_run (
                    id, session_id, turn_id, state, owner_instance, lease_until,
                    last_event_seq, error_code, error_message, created_at,
                    updated_at, finished_at, version
                ) VALUES (?, ?, ?, 'COMPLETED', NULL, NULL, 1, NULL, NULL,
                          CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
                """, legacyRunId, legacySessionId, legacyTurnId);
        jdbcTemplate.update("""
                INSERT INTO ms_agent_run_event (
                    run_id, seq, type, payload_json, occurred_at
                ) VALUES (?, 1, 'RUN_COMPLETED', '{}', CURRENT_TIMESTAMP)
                """, legacyRunId);

        assertThat(sessionDomainService.requireById(legacySessionId).getId())
                .isEqualTo(legacySessionId);
        assertThat(turnDomainService.findById(legacyTurnId).orElseThrow().getId())
                .isEqualTo(legacyTurnId);
        assertThat(runDomainService.requireById(legacyRunId).getId())
                .isEqualTo(legacyRunId);
        List<AgentRunEvent> legacyEvents = runEventDomainService.findAfter(
                AgentRunEventCursorQuery.builder()
                        .runId(legacyRunId)
                        .afterSeq(0L)
                        .build());
        assertThat(legacyEvents).singleElement().satisfies(event -> {
            assertThat(event.getRunId()).isEqualTo(legacyRunId);
            assertThat(event.getSeq()).isEqualTo(1L);
        });
    }

    @Test
    void terminalTransactionRollsBackEveryAggregateWhenLaterStepFails() {
        Instant now = clock.instant();
        AgentSession session = sessionDomainService.create(CreateAgentSessionCommand.builder()
                .ownerUserId(OWNER_USER_ID_VALUE)
                .agentCode("math-assistant")
                .build());
        AgentTurn turn = turnDomainService.create(CreateAgentTurnCommand.builder()
                .sessionId(session.getId())
                .content("atomicity")
                .build());
        AgentRun run = runDomainService.create(CreateAgentRunCommand.builder()
                .sessionId(session.getId())
                .turnId(turn.getId())
                .build());
        turnDomainService.assignRun(AssignAgentTurnRunCommand.builder()
                .turnId(turn.getId())
                .runId(run.getId())
                .build());
        sessionDomainService.activateRun(ActivateAgentRunCommand.builder()
                .sessionId(session.getId())
                .ownerUserId(OWNER_USER_ID_VALUE)
                .runId(run.getId())
                .occurredAt(now)
                .build());
        runDomainService.claim(AgentRunClaimCommand.builder()
                .runId(run.getId())
                .ownerInstance("atomicity-test")
                .leaseUntil(now.plusSeconds(120))
                .occurredAt(now)
                .build());
        runTransactionService.start(AgentRunStartCommand.builder()
                .runId(run.getId())
                .turnId(turn.getId())
                .occurredAt(now)
                .build());

        assertThatThrownBy(() -> runTransactionService.finalizeRun(
                AgentRunFinalizationCommand.builder()
                        .runId(run.getId())
                        .turnId("missing-turn")
                        .sessionId(session.getId())
                        .expectedState(RunState.RUNNING_MODEL)
                        .targetState(RunState.COMPLETED)
                        .finalText("done")
                        .occurredAt(now)
                        .build()))
                .isInstanceOf(ProjectException.class);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT state FROM ms_agent_run WHERE id = ?",
                String.class,
                run.getId())).isEqualTo("RUNNING_MODEL");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT active_run_id FROM ms_agent_session WHERE id = ?",
                String.class,
                session.getId())).isEqualTo(run.getId());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM ms_agent_turn WHERE id = ?",
                String.class,
                turn.getId())).isEqualTo("RUNNING");
    }

    private JsonNode postJson(
            String path,
            String body,
            String userId) throws Exception {
        return postJson(path, body, userId, Map.of());
    }

    private JsonNode postJson(
            String path,
            String body,
            String userId,
            Map<String, String> extraHeaders) throws Exception {
        Map<String, String> headers = new LinkedHashMap<>(extraHeaders);
        headers.put("X-MS-User-Id", userId);
        HttpResponse<String> response = postRawJson(path, body, headers);
        assertThat(response.statusCode()).isBetween(200, 299);
        return JSON.readTree(response.body());
    }

    private HttpResponse<String> postRawJson(
            String path,
            String body,
            Map<String, String> headers) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        headers.forEach(builder::header);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> streamEvents(
            String eventsUrl,
            String userId,
            String afterSeq) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(eventsUrl))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "text/event-stream")
                .header("X-MS-User-Id", userId)
                .header("X-MS-After-Seq", afterSeq)
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode getJson(String path, String userId) throws Exception {
        HttpResponse<String> response =
                getRaw(path, Map.of("X-MS-User-Id", userId));
        assertThat(response.statusCode()).isEqualTo(200);
        return JSON.readTree(response.body());
    }

    private HttpResponse<String> getRaw(
            String path,
            Map<String, String> headers) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .timeout(Duration.ofSeconds(10))
                .GET();
        headers.forEach(builder::header);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void assertSnowflakeId(String id) {
        assertThat(id).matches(SNOWFLAKE_ID);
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

        @Bean
        TestEchoTool testEchoTool(Clock clock) {
            return new TestEchoTool(clock);
        }
    }
}
