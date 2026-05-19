-- V001__base_schema.sql
-- Story S-004: Flyway migration pipeline and base schema
-- Bounded context: infrastructure (auth / workspace foundation)
-- DB engine: PostgreSQL 16

-- UP

CREATE TABLE workspaces (
    id         UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL    DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL    DEFAULT NOW()
);

CREATE TABLE users (
    id            UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    provider      VARCHAR(50)   NOT NULL,               -- 'GOOGLE' | 'GITHUB'
    provider_id   VARCHAR(255)  NOT NULL,
    email         VARCHAR(255)  NOT NULL,
    display_name  VARCHAR(255),
    avatar_url    VARCHAR(1024),
    workspace_id  UUID          NOT NULL REFERENCES workspaces(id),
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    last_login_at TIMESTAMPTZ,
    deleted_at    TIMESTAMPTZ                            -- soft delete (GDPR)
);

-- Uniqueness constraints on users
-- NOTE: PostgreSQL auto-creates btree indexes for UNIQUE constraints,
--       so no separate CREATE INDEX is needed for (email) or (provider, provider_id).
ALTER TABLE users ADD CONSTRAINT uq_users_provider_provider_id UNIQUE (provider, provider_id);
ALTER TABLE users ADD CONSTRAINT uq_users_email                UNIQUE (email);

-- FK index only (not covered by a UNIQUE constraint)
CREATE INDEX idx_users_workspace_id ON users (workspace_id);

CREATE TABLE workspace_members (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    workspace_id UUID        NOT NULL REFERENCES workspaces(id),
    user_id      UUID        NOT NULL REFERENCES users(id),
    role         VARCHAR(50) NOT NULL DEFAULT 'MEMBER',  -- 'OWNER' | 'MEMBER' | 'VIEWER'
    joined_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_workspace_members_workspace_user UNIQUE (workspace_id, user_id)
);

-- FK indexes on workspace_members
CREATE INDEX idx_workspace_members_workspace_id ON workspace_members (workspace_id);
CREATE INDEX idx_workspace_members_user_id      ON workspace_members (user_id);

CREATE TABLE audit_logs (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID         REFERENCES users(id),     -- nullable: pre-auth events
    workspace_id UUID         REFERENCES workspaces(id),
    event_type   VARCHAR(100) NOT NULL,                 -- 'LOGIN', 'LOGOUT', 'TRANSACTION_CREATE', …
    entity_type  VARCHAR(100),                          -- 'USER', 'TRANSACTION', …
    entity_id    UUID,
    ip_address   INET,
    metadata     JSONB,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
    -- NO updated_at: this table is append-only
);

COMMENT ON TABLE audit_logs IS 'Append-only immutable audit trail. No UPDATE or DELETE operations permitted on this table.';

-- Enforce append-only at the DB level: reject any UPDATE or DELETE attempt
CREATE OR REPLACE FUNCTION fn_audit_logs_no_mutation()
    RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'audit_logs is append-only: % operations are not permitted', TG_OP;
END;
$$;

CREATE TRIGGER trg_audit_logs_no_update
    BEFORE UPDATE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION fn_audit_logs_no_mutation();

CREATE TRIGGER trg_audit_logs_no_delete
    BEFORE DELETE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION fn_audit_logs_no_mutation();

-- FK + query indexes on audit_logs
CREATE INDEX idx_audit_logs_user_id      ON audit_logs (user_id);
CREATE INDEX idx_audit_logs_workspace_id ON audit_logs (workspace_id);
CREATE INDEX idx_audit_logs_event_type   ON audit_logs (event_type);
CREATE INDEX idx_audit_logs_created_at   ON audit_logs (created_at);

-- DOWN

DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS workspace_members;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS workspaces;
DROP FUNCTION IF EXISTS fn_audit_logs_no_mutation() CASCADE;
