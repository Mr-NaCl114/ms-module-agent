-- Move the Spring AI session store under the Agent table naming convention.
-- Table and index renames keep all existing rows and foreign-key relationships.

RENAME TABLE AI_SESSION TO ms_agent_memory_session,
             AI_SESSION_INDEX TO ms_agent_memory_session_index,
             AI_SESSION_EVENT TO ms_agent_memory_session_event;

ALTER TABLE ms_agent_memory_session
    RENAME INDEX idx_ai_session_expires_at TO idx_agent_memory_session_expires_at;

ALTER TABLE ms_agent_memory_session_index
    RENAME INDEX idx_ai_session_index_name_value TO idx_agent_memory_session_index_name_value;

ALTER TABLE ms_agent_memory_session_index
    DROP FOREIGN KEY fk_ai_session_index_session,
    ADD CONSTRAINT fk_agent_memory_session_index_session
        FOREIGN KEY (session_id) REFERENCES ms_agent_memory_session (id) ON DELETE CASCADE;

ALTER TABLE ms_agent_memory_session_event
    RENAME INDEX uq_ai_session_event_seq TO uk_agent_memory_session_event_seq,
    RENAME INDEX idx_ai_session_event_session_seq TO idx_agent_memory_session_event_session_seq,
    RENAME INDEX idx_ai_session_event_session_type_seq TO idx_agent_memory_session_event_type_seq;

ALTER TABLE ms_agent_memory_session_event
    DROP FOREIGN KEY fk_ai_session_event_session,
    ADD CONSTRAINT fk_agent_memory_session_event_session
        FOREIGN KEY (session_id) REFERENCES ms_agent_memory_session (id) ON DELETE CASCADE;
