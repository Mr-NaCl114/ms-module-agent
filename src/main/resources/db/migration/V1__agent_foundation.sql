-- Spring AI 2.1.0 official MySQL session schema and Agent business schema.
-- Legacy draft tables are left untouched so an upgrade cannot silently delete data.

CREATE TABLE IF NOT EXISTS AI_SESSION (
    id            VARCHAR(255) COLLATE utf8mb4_bin NOT NULL PRIMARY KEY,
    created_at    DATETIME(6) NOT NULL,
    expires_at    DATETIME(6),
    metadata      LONGTEXT NOT NULL,
    event_version BIGINT NOT NULL DEFAULT 0,
    INDEX idx_ai_session_expires_at (expires_at)
);

CREATE TABLE IF NOT EXISTS AI_SESSION_INDEX (
    session_id VARCHAR(255) COLLATE utf8mb4_bin NOT NULL,
    attr_name  VARCHAR(255) COLLATE utf8mb4_bin NOT NULL,
    attr_value VARCHAR(512) COLLATE utf8mb4_bin NOT NULL,
    PRIMARY KEY (session_id, attr_name),
    INDEX idx_ai_session_index_name_value (attr_name, attr_value),
    CONSTRAINT fk_ai_session_index_session
        FOREIGN KEY (session_id) REFERENCES AI_SESSION (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS AI_SESSION_EVENT (
    seq             BIGINT NOT NULL AUTO_INCREMENT,
    id              VARCHAR(255) COLLATE utf8mb4_bin NOT NULL PRIMARY KEY,
    session_id      VARCHAR(255) COLLATE utf8mb4_bin NOT NULL,
    timestamp       DATETIME(6) NOT NULL,
    event_type      VARCHAR(64) NOT NULL DEFAULT 'MESSAGE',
    message_type    VARCHAR(20),
    message_content LONGTEXT,
    payload         LONGTEXT NOT NULL,
    synthetic       TINYINT(1) NOT NULL DEFAULT 0,
    metadata        LONGTEXT NOT NULL,
    UNIQUE KEY uq_ai_session_event_seq (seq),
    INDEX idx_ai_session_event_session_seq (session_id, seq),
    INDEX idx_ai_session_event_session_type_seq (session_id, event_type, seq),
    CONSTRAINT fk_ai_session_event_session
        FOREIGN KEY (session_id) REFERENCES AI_SESSION (id) ON DELETE CASCADE
);

CREATE TABLE ms_agent_definition (
    id                BIGINT NOT NULL AUTO_INCREMENT,
    system_key        VARCHAR(32) NOT NULL,
    agent_code        VARCHAR(64) NOT NULL,
    name              VARCHAR(128) NOT NULL,
    role_description  VARCHAR(2000) NOT NULL,
    system_prompt     TEXT NOT NULL,
    tool_prompt       TEXT NOT NULL,
    enabled           TINYINT(1) NOT NULL DEFAULT 1,
    version           INT NOT NULL DEFAULT 0,
    created_at        DATETIME(3) NOT NULL,
    updated_at        DATETIME(3) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_definition_system_key (system_key),
    UNIQUE KEY uk_agent_definition_code (agent_code)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ms_agent_model_provider (
    id                  BIGINT NOT NULL AUTO_INCREMENT,
    scope               VARCHAR(16) NOT NULL,
    owner_user_id       BIGINT NULL,
    name                VARCHAR(128) NOT NULL,
    base_url            VARCHAR(512) NOT NULL,
    model               VARCHAR(191) NOT NULL,
    context_window      INT NOT NULL,
    max_output_tokens   INT NOT NULL,
    reasoning_effort    VARCHAR(16) NULL,
    enabled             TINYINT(1) NOT NULL DEFAULT 1,
    default_key         VARCHAR(32) NULL,
    api_key_ciphertext  TEXT NULL,
    api_key_hint        VARCHAR(16) NULL,
    version             INT NOT NULL DEFAULT 0,
    created_at          DATETIME(3) NOT NULL,
    updated_at          DATETIME(3) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_provider_default (default_key),
    INDEX idx_agent_provider_owner (owner_user_id, enabled)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ms_agent_session (
    id                  VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    owner_user_id       BIGINT NOT NULL,
    provider_id         BIGINT NOT NULL,
    agent_definition_id BIGINT NOT NULL,
    title               VARCHAR(255) NULL,
    status              VARCHAR(16) NOT NULL,
    active_run_id       VARCHAR(64) COLLATE utf8mb4_bin NULL,
    last_activity_at    DATETIME(3) NOT NULL,
    expires_at          DATETIME(3) NOT NULL,
    version             INT NOT NULL DEFAULT 0,
    created_at          DATETIME(3) NOT NULL,
    updated_at          DATETIME(3) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_agent_session_owner_activity (owner_user_id, last_activity_at),
    INDEX idx_agent_session_expiry (expires_at),
    CONSTRAINT fk_agent_session_provider
        FOREIGN KEY (provider_id) REFERENCES ms_agent_model_provider (id),
    CONSTRAINT fk_agent_session_definition
        FOREIGN KEY (agent_definition_id) REFERENCES ms_agent_definition (id)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ms_agent_turn (
    id               VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    session_id       VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    idempotency_key  VARCHAR(128) NOT NULL,
    request_hash     CHAR(64) NOT NULL,
    content          MEDIUMTEXT NOT NULL,
    status           VARCHAR(24) NOT NULL,
    deadline         DATETIME(3) NOT NULL,
    model_calls      INT NOT NULL DEFAULT 0,
    tool_calls       INT NOT NULL DEFAULT 0,
    final_run_id     VARCHAR(64) COLLATE utf8mb4_bin NULL,
    response_text    MEDIUMTEXT NULL,
    error_code       VARCHAR(64) NULL,
    created_at       DATETIME(3) NOT NULL,
    finished_at      DATETIME(3) NULL,
    version          INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_turn_idempotency (session_id, idempotency_key),
    INDEX idx_agent_turn_session_created (session_id, created_at),
    CONSTRAINT fk_agent_turn_session
        FOREIGN KEY (session_id) REFERENCES ms_agent_session (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ms_agent_run (
    id                   VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    turn_id              VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    session_id           VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    status               VARCHAR(24) NOT NULL,
    owner_instance       VARCHAR(128) NOT NULL,
    lease_until          DATETIME(3) NULL,
    version              INT NOT NULL DEFAULT 0,
    last_event_seq       BIGINT NOT NULL DEFAULT 0,
    config_snapshot_json LONGTEXT NULL,
    usage_json           LONGTEXT NULL,
    error_code           VARCHAR(64) NULL,
    error_message        VARCHAR(2000) NULL,
    started_at           DATETIME(3) NULL,
    finished_at          DATETIME(3) NULL,
    created_at           DATETIME(3) NOT NULL,
    updated_at           DATETIME(3) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_run_turn (turn_id),
    INDEX idx_agent_run_session_status (session_id, status),
    INDEX idx_agent_run_lease (status, lease_until),
    CONSTRAINT fk_agent_run_turn
        FOREIGN KEY (turn_id) REFERENCES ms_agent_turn (id) ON DELETE CASCADE,
    CONSTRAINT fk_agent_run_session
        FOREIGN KEY (session_id) REFERENCES ms_agent_session (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ms_agent_run_event (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    event_id     VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    run_id       VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    seq          BIGINT NOT NULL,
    type         VARCHAR(64) NOT NULL,
    payload_json LONGTEXT NOT NULL,
    created_at   DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_event_id (event_id),
    UNIQUE KEY uk_agent_event_run_seq (run_id, seq),
    INDEX idx_agent_event_created (created_at),
    CONSTRAINT fk_agent_event_run
        FOREIGN KEY (run_id) REFERENCES ms_agent_run (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ms_agent_approval (
    id                       VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    run_id                   VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    paused_session_event_id  VARCHAR(255) COLLATE utf8mb4_bin NOT NULL,
    tool_call_keys_json      LONGTEXT NOT NULL,
    decisions_json           LONGTEXT NULL,
    status                   VARCHAR(16) NOT NULL,
    version                  INT NOT NULL DEFAULT 0,
    idempotency_key          VARCHAR(128) NULL,
    decision_hash            CHAR(64) NULL,
    expires_at               DATETIME(3) NOT NULL,
    resolved_at              DATETIME(3) NULL,
    resolved_by_user_id      BIGINT NULL,
    created_at               DATETIME(3) NOT NULL,
    updated_at               DATETIME(3) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_agent_approval_run_created (run_id, created_at),
    INDEX idx_agent_approval_status_expiry (status, expires_at),
    CONSTRAINT fk_agent_approval_run
        FOREIGN KEY (run_id) REFERENCES ms_agent_run (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
