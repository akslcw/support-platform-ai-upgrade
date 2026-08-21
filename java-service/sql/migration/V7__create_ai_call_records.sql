CREATE TABLE ai_call_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trace_id VARCHAR(64) NOT NULL,
    feature VARCHAR(64) NOT NULL,
    outcome VARCHAR(16) NOT NULL,
    result_kind VARCHAR(32) NOT NULL,
    ticket_id BIGINT NULL,
    requested_by_user_id BIGINT NULL,
    duration_ms BIGINT NOT NULL,
    upstream_status INT NULL,
    failure_type VARCHAR(32) NULL,
    result_metadata VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_ai_call_trace_id (trace_id),
    INDEX idx_ai_call_ticket_created (ticket_id, created_at),
    INDEX idx_ai_call_user_created (requested_by_user_id, created_at),
    INDEX idx_ai_call_feature_outcome_created (feature, outcome, created_at)
);
