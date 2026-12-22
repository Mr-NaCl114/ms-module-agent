package com.lods.agent.infrastructure.repo;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证 Spring AI 会话表 V2 迁移保留旧数据并完成规范化。
 * 核心跳转：Flyway V1 -> 存量数据 -> Flyway V2 -> ms_agent_memory_session*。
 */
@Testcontainers(disabledWithoutDocker = true)
class SessionSchemaMigrationTest {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("ms_agent")
            .withUsername("agent")
            .withPassword("agent-test-password");

    @Test
    void v2RenamesTablesAndPreservesExistingRows() {
        DataSource dataSource = new DriverManagerDataSource(
                MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .target("1")
                .load()
                .migrate();

        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("""
                INSERT INTO AI_SESSION (id, created_at, expires_at, metadata, event_version)
                VALUES ('legacy-session', ?, ?, '{}', 1)
                """, now, now.plusDays(1));
        jdbc.update("""
                INSERT INTO AI_SESSION_INDEX (session_id, attr_name, attr_value)
                VALUES ('legacy-session', 'principalName', '42')
                """);
        jdbc.update("""
                INSERT INTO AI_SESSION_EVENT
                    (id, session_id, timestamp, event_type, message_type, message_content,
                     payload, synthetic, metadata)
                VALUES ('legacy-event', 'legacy-session', ?, 'MESSAGE', 'USER', 'legacy',
                        '{}', 0, '{}')
                """, now);

        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        assertThat(tableCount(jdbc, "ms_agent_memory_session")).isEqualTo(1);
        assertThat(tableCount(jdbc, "ms_agent_memory_session_index")).isEqualTo(1);
        assertThat(tableCount(jdbc, "ms_agent_memory_session_event")).isEqualTo(1);
        assertThat(tableCount(jdbc, "AI_SESSION")).isZero();
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM ms_agent_memory_session", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM ms_agent_memory_session_index", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM ms_agent_memory_session_event", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT message_content FROM ms_agent_memory_session_event WHERE id = 'legacy-event'",
                String.class)).isEqualTo("legacy");
        assertThat(indexCount(jdbc, "ms_agent_memory_session", "idx_agent_memory_session_expires_at"))
                .isEqualTo(1);
        assertThat(indexCount(jdbc, "ms_agent_memory_session_event",
                "idx_agent_memory_session_event_session_seq")).isEqualTo(1);
        assertThat(constraintCount(jdbc, "ms_agent_memory_session_event",
                "fk_agent_memory_session_event_session")).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                        + "AND table_name = 'flyway_schema_history'",
                Integer.class)).isEqualTo(1);
    }

    private static int tableCount(JdbcTemplate jdbc, String tableName) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class, tableName);
    }

    private static int indexCount(JdbcTemplate jdbc, String tableName, String indexName) {
        return jdbc.queryForObject(
                "SELECT COUNT(DISTINCT index_name) FROM information_schema.statistics "
                        + "WHERE table_schema = DATABASE() AND table_name = ? AND index_name = ?",
                Integer.class, tableName, indexName);
    }

    private static int constraintCount(JdbcTemplate jdbc, String tableName, String constraintName) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.table_constraints "
                        + "WHERE constraint_schema = DATABASE() AND table_name = ? AND constraint_name = ?",
                Integer.class, tableName, constraintName);
    }
}
