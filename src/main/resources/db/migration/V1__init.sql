CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(80)  NOT NULL UNIQUE,
    email      VARCHAR(160) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(20)  NOT NULL,
    enabled    BOOLEAN      NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL
);

CREATE TABLE rate_limit_policy (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(80)  NOT NULL UNIQUE,
    path_pattern        VARCHAR(255) NOT NULL,
    http_method         VARCHAR(10),
    scope               VARCHAR(20)  NOT NULL,
    algorithm           VARCHAR(20)  NOT NULL,
    capacity            INTEGER      NOT NULL,
    refill_tokens       INTEGER      NOT NULL,
    refill_period_ms    BIGINT       NOT NULL,
    block_duration_ms   BIGINT       NOT NULL,
    violation_threshold INTEGER      NOT NULL,
    priority            INTEGER      NOT NULL,
    enabled             BOOLEAN      NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL,
    updated_at          TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_policy_enabled_priority ON rate_limit_policy (enabled, priority);

CREATE TABLE blocked_client (
    id           BIGSERIAL PRIMARY KEY,
    client_key   VARCHAR(160) NOT NULL,
    client_type  VARCHAR(20)  NOT NULL,
    reason       VARCHAR(40)  NOT NULL,
    policy_name  VARCHAR(80),
    blocked_at   TIMESTAMPTZ  NOT NULL,
    expires_at   TIMESTAMPTZ  NOT NULL,
    active       BOOLEAN      NOT NULL,
    unblocked_by VARCHAR(120),
    unblocked_at TIMESTAMPTZ
);

CREATE INDEX idx_blocked_client_key_active ON blocked_client (client_key, active);
CREATE INDEX idx_blocked_client_expires_at ON blocked_client (expires_at);

CREATE TABLE audit_log (
    id          BIGSERIAL PRIMARY KEY,
    event_type  VARCHAR(40)  NOT NULL,
    client_key  VARCHAR(160),
    client_type VARCHAR(20),
    path        VARCHAR(255),
    http_method VARCHAR(10),
    policy_name VARCHAR(80),
    details     JSONB,
    occurred_at TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_audit_log_occurred_at ON audit_log (occurred_at DESC);
CREATE INDEX idx_audit_log_client_key ON audit_log (client_key);
