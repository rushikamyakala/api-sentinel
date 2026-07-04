-- API Sentinel Database Schema
-- Version: V1__Initial_Schema

-- ==========================================
-- ROLES TABLE
-- ==========================================
CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- USERS TABLE
-- ==========================================
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(100) NOT NULL UNIQUE,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    first_name      VARCHAR(100),
    last_name       VARCHAR(100),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at   TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version         BIGINT NOT NULL DEFAULT 0
);

-- ==========================================
-- USER_ROLES TABLE
-- ==========================================
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- ==========================================
-- REFRESH_TOKENS TABLE
-- ==========================================
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(500) NOT NULL UNIQUE,
    expires_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    is_revoked  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- ENVIRONMENTS TABLE
-- ==========================================
CREATE TABLE environments (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    color       VARCHAR(20) DEFAULT '#6366f1',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, name)
);

-- ==========================================
-- API_TAGS TABLE
-- ==========================================
CREATE TABLE api_tags (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    color       VARCHAR(20) DEFAULT '#6366f1',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, name)
);

-- ==========================================
-- APIS TABLE
-- ==========================================
CREATE TABLE apis (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    environment_id      BIGINT REFERENCES environments(id) ON DELETE SET NULL,
    name                VARCHAR(255) NOT NULL,
    url                 TEXT NOT NULL,
    method              VARCHAR(10) NOT NULL DEFAULT 'GET',
    headers             JSONB,
    request_body        TEXT,
    auth_type           VARCHAR(50) DEFAULT 'NONE',
    auth_value          TEXT,
    timeout_ms          INTEGER NOT NULL DEFAULT 10000,
    check_interval_ms   INTEGER NOT NULL DEFAULT 60000,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    is_monitoring_paused BOOLEAN NOT NULL DEFAULT FALSE,
    expected_status_code INTEGER DEFAULT 200,
    description         TEXT,
    last_checked_at     TIMESTAMP WITH TIME ZONE,
    last_status         VARCHAR(20) DEFAULT 'UNKNOWN',
    last_response_time  BIGINT,
    uptime_percentage   DECIMAL(5,2) DEFAULT 100.00,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version             BIGINT NOT NULL DEFAULT 0
);

-- ==========================================
-- API_TAG_MAPPING TABLE
-- ==========================================
CREATE TABLE api_tag_mapping (
    api_id  BIGINT NOT NULL REFERENCES apis(id) ON DELETE CASCADE,
    tag_id  BIGINT NOT NULL REFERENCES api_tags(id) ON DELETE CASCADE,
    PRIMARY KEY (api_id, tag_id)
);

-- ==========================================
-- RESPONSE_HISTORY TABLE
-- ==========================================
CREATE TABLE response_history (
    id              BIGSERIAL PRIMARY KEY,
    api_id          BIGINT NOT NULL REFERENCES apis(id) ON DELETE CASCADE,
    status_code     INTEGER,
    response_time   BIGINT,
    is_healthy      BOOLEAN NOT NULL DEFAULT FALSE,
    error_type      VARCHAR(100),
    error_message   TEXT,
    dns_lookup_time BIGINT,
    ssl_handshake_time BIGINT,
    retry_count     INTEGER DEFAULT 0,
    checked_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- API_CHECKS TABLE
-- ==========================================
CREATE TABLE api_checks (
    id              BIGSERIAL PRIMARY KEY,
    api_id          BIGINT NOT NULL REFERENCES apis(id) ON DELETE CASCADE,
    status          VARCHAR(20) NOT NULL,
    message         TEXT,
    response_time   BIGINT,
    checked_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- ALERTS TABLE
-- ==========================================
CREATE TABLE alerts (
    id              BIGSERIAL PRIMARY KEY,
    api_id          BIGINT NOT NULL REFERENCES apis(id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    alert_type      VARCHAR(50) NOT NULL,
    severity        VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status          VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    title           VARCHAR(255) NOT NULL,
    message         TEXT,
    threshold_value DECIMAL(10,2),
    actual_value    DECIMAL(10,2),
    acknowledged_at TIMESTAMP WITH TIME ZONE,
    resolved_at     TIMESTAMP WITH TIME ZONE,
    acknowledged_by BIGINT REFERENCES users(id),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- NOTIFICATIONS TABLE
-- ==========================================
CREATE TABLE notifications (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    alert_id    BIGINT REFERENCES alerts(id) ON DELETE SET NULL,
    type        VARCHAR(50) NOT NULL,
    title       VARCHAR(255) NOT NULL,
    message     TEXT,
    is_read     BOOLEAN NOT NULL DEFAULT FALSE,
    read_at     TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- AUDIT_LOGS TABLE
-- ==========================================
CREATE TABLE audit_logs (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id   BIGINT,
    old_value   JSONB,
    new_value   JSONB,
    ip_address  VARCHAR(45),
    user_agent  TEXT,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ==========================================
-- INDEXES
-- ==========================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_apis_user_id ON apis(user_id);
CREATE INDEX idx_apis_is_active ON apis(is_active);
CREATE INDEX idx_apis_last_checked ON apis(last_checked_at);
CREATE INDEX idx_response_history_api_id ON response_history(api_id);
CREATE INDEX idx_response_history_checked_at ON response_history(checked_at);
CREATE INDEX idx_response_history_api_checked ON response_history(api_id, checked_at DESC);
CREATE INDEX idx_alerts_api_id ON alerts(api_id);
CREATE INDEX idx_alerts_user_id ON alerts(user_id);
CREATE INDEX idx_alerts_status ON alerts(status);
CREATE INDEX idx_alerts_created_at ON alerts(created_at DESC);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);

-- ==========================================
-- SEED DATA
-- ==========================================
INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'System Administrator with full access'),
    ('DEVELOPER', 'Developer who can manage their own APIs'),
    ('VIEWER', 'Read-only access to dashboards');

-- Default admin user (password: Admin@123)
INSERT INTO users (username, email, password, first_name, last_name, is_active, is_email_verified)
VALUES ('admin', 'admin@apisentinel.com',
        '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPJXJa/e8p8Ry',
        'System', 'Admin', TRUE, TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';
