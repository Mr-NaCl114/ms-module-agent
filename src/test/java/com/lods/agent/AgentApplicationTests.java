package com.lods.agent;

import com.lods.agent.domain.model.session.AgentSession;
import com.lods.agent.domain.model.provider.ProviderScope;
import com.lods.agent.domain.service.provider.ModelProviderDomainService;
import com.lods.agent.domain.service.session.AgentSessionDomainService;
import com.lods.agent.domain.model.session.SaveAgentSessionCommand;
import com.lods.agent.infrastructure.repo.AgentMemorySessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.EventQuery;
import org.springframework.ai.session.EventType;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class AgentApplicationTests {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("ms_agent")
            .withUsername("agent")
            .withPassword("agent-test-password");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private AgentSessionDomainService sessionDomainService;

    @Autowired
    private ModelProviderDomainService providerDomainService;

    @Test
    void flywayCreatesSessionAndBusinessSchema() {
        assertThat(sessionRepository).isInstanceOf(AgentMemorySessionRepository.class);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'ms_agent_memory_session'",
                Integer.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'ms_agent_memory_session_index'",
                Integer.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'ms_agent_memory_session_event'",
                Integer.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'AI_SESSION'",
                Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'ms_agent_run'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void sessionMemoryPersistsMessagesAcrossServiceCalls() {
        String sessionId = "test-session-memory";
        sessionService.create(CreateSessionRequest.builder()
                .id(sessionId)
                .timeToLive(Duration.ofDays(1))
                .build());
        sessionService.appendMessage(sessionId, new UserMessage("连续对话测试"));

        assertThat(sessionService.getMessages(sessionId))
                .singleElement()
                .extracting(message -> message.getText())
                .isEqualTo("连续对话测试");
    }

    @Test
    void sessionEventsKeepIdempotencyCasAndActiveViewSemantics() {
        String sessionId = "event-semantics-" + UUID.randomUUID();
        sessionService.create(CreateSessionRequest.builder()
                .id(sessionId)
                .timeToLive(Duration.ofDays(1))
                .build());

        SessionEvent first = messageEvent(sessionId, "event-first", new UserMessage("first turn"));
        SessionEvent second = messageEvent(sessionId, "event-second", new UserMessage("second turn"));
        sessionRepository.appendEvent(first);
        long versionAfterFirst = sessionRepository.getEventVersion(sessionId);

        sessionRepository.appendEvent(first);
        assertThat(sessionRepository.getEventVersion(sessionId)).isEqualTo(versionAfterFirst);
        assertThat(sessionRepository.findEvents(sessionId, EventFilter.all()))
                .extracting(SessionEvent::getId)
                .containsExactly("event-first");

        assertThat(sessionRepository.appendEvents(sessionId, List.of(second), versionAfterFirst)).isTrue();
        assertThat(sessionRepository.appendEvents(sessionId,
                List.of(messageEvent(sessionId, "event-stale", new UserMessage("stale"))),
                versionAfterFirst)).isFalse();
        assertThat(sessionRepository.findEvents(sessionId, EventFilter.all()))
                .extracting(SessionEvent::getId)
                .containsExactly("event-first", "event-second");

        String summaryId = "event-summary";
        SessionEvent summary = SessionEvent.builder()
                .id(summaryId)
                .sessionId(sessionId)
                .message(new AssistantMessage("summary of the first turn"))
                .metadata(SessionEvent.METADATA_SYNTHETIC, true)
                .build();
        SessionEvent boundary = SessionEvent.builder()
                .id("event-boundary")
                .sessionId(sessionId)
                .type(EventType.COMPACTION)
                .payload(Map.of(
                        "pinnedEventIds", List.of(),
                        "summaryEventIds", List.of(summaryId),
                        "preservedEventIds", List.of("event-second"),
                        "coveredEventCount", 1,
                        "tokensEstimatedSaved", 3,
                        "strategy", "test"))
                .build();
        long versionBeforeCompaction = sessionRepository.getEventVersion(sessionId);
        assertThat(sessionRepository.appendEvents(sessionId, List.of(boundary, summary),
                versionBeforeCompaction)).isTrue();

        assertThat(sessionRepository.findEvents(sessionId, EventFilter.active()))
                .extracting(SessionEvent::getId)
                .containsExactly(summaryId, "event-second");
        assertThat(sessionRepository.searchEvents(sessionId, EventQuery.keyword("first")))
                .extracting(SessionEvent::getId)
                .containsExactly("event-first");
    }

    @Test
    void assignedSessionIdUsesInsertAndReleaseCanPersistNullRunId() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        jdbcTemplate.update("""
                INSERT INTO ms_agent_definition
                    (id, system_key, agent_code, name, role_description, system_prompt,
                     tool_prompt, enabled, version, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, 1, 0, ?, ?)
                """, 8101L, "TEST", "test-agent", "Test Agent", "role",
                "system", "tools", now, now);
        jdbcTemplate.update("""
                INSERT INTO ms_agent_model_provider
                    (id, scope, name, base_url, model, context_window, max_output_tokens,
                     enabled, default_key, version, created_at, updated_at)
                VALUES (?, 'GLOBAL', ?, ?, ?, 8192, 1024, 1, ?, 0, ?, ?)
                """, 8102L, "Test Provider", "http://127.0.0.1:18080/v1",
                "test-model", "TEST", now, now);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT scope FROM ms_agent_model_provider WHERE id = ?",
                String.class, 8102L)).isEqualTo("GLOBAL");
        assertThat(providerDomainService.findById(8102L).getScope()).isEqualTo(ProviderScope.GLOBAL);

        AgentSession session = new AgentSession();
        session.setId("assigned-session-id");
        session.setOwnerUserId(42L);
        session.setProviderId(8102L);
        session.setAgentDefinitionId(8101L);
        session.setTitle("Assigned ID");
        session.setStatus("ACTIVE");
        session.setActiveRunId("run-before-release");
        session.setLastActivityAt(now);
        session.setExpiresAt(now.plusDays(1));
        session.setVersion(0);
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        sessionDomainService.save(new SaveAgentSessionCommand(session));

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ms_agent_session WHERE id = ?",
                Integer.class, session.getId())).isEqualTo(1);

        session.setActiveRunId(null);
        session.setVersion(1);
        session.setUpdatedAt(now.plusMinutes(1));
        sessionDomainService.save(new SaveAgentSessionCommand(session));

        assertThat(jdbcTemplate.queryForObject(
                "SELECT active_run_id FROM ms_agent_session WHERE id = ?",
                String.class, session.getId())).isNull();
    }

    private static SessionEvent messageEvent(String sessionId, String id,
                                             org.springframework.ai.chat.messages.Message message) {
        return SessionEvent.builder()
                .id(id)
                .sessionId(sessionId)
                .message(message)
                .build();
    }
}
