CREATE TABLE users (
    id bigint NOT NULL,
    username varchar(100) NOT NULL,
    password_hash varchar(255) NOT NULL,
    user_type varchar(32) NOT NULL,
    enabled boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT ck_users_user_type CHECK (user_type IN ('SYSADMIN', 'ORGANIZATION_USER'))
);

CREATE TABLE sysadmin_privileges (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    privilege varchar(100) NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_sysadmin_privileges PRIMARY KEY (id),
    CONSTRAINT uk_sysadmin_privileges_user_id_privilege UNIQUE (user_id, privilege)
);

CREATE TABLE organization_user_privileges (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    organization_id bigint NOT NULL,
    privilege varchar(100) NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_organization_user_privileges PRIMARY KEY (id),
    CONSTRAINT uk_organization_user_privileges_user_id_organization_id_privilege
        UNIQUE (user_id, organization_id, privilege)
);

CREATE INDEX idx_sysadmin_privileges_user_id ON sysadmin_privileges (user_id);
CREATE INDEX idx_organization_user_privileges_user_id
    ON organization_user_privileges (user_id);
CREATE INDEX idx_organization_user_privileges_organization_id
    ON organization_user_privileges (organization_id);

COMMENT ON TABLE users IS 'Local username and password accounts used by the authorization server.';
COMMENT ON COLUMN users.id IS 'Application-generated user identifier.';
COMMENT ON COLUMN users.username IS 'Unique case-sensitive local login name.';
COMMENT ON COLUMN users.password_hash IS 'Password encoded by the configured Spring Security password encoder.';
COMMENT ON COLUMN users.user_type IS 'Exclusive account type: SYSADMIN or ORGANIZATION_USER.';
COMMENT ON COLUMN users.enabled IS 'Whether username and password authentication is allowed.';
COMMENT ON COLUMN users.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN users.created_at IS 'Record creation instant.';
COMMENT ON COLUMN users.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN users.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN users.updated_by IS 'Identifier of the actor that most recently updated the record.';

COMMENT ON TABLE sysadmin_privileges IS 'Global privileges granted only to system administrator users.';
COMMENT ON COLUMN sysadmin_privileges.id IS 'Application-generated privilege grant identifier.';
COMMENT ON COLUMN sysadmin_privileges.user_id IS 'System administrator user receiving the privilege.';
COMMENT ON COLUMN sysadmin_privileges.privilege IS 'Global system privilege name.';
COMMENT ON COLUMN sysadmin_privileges.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN sysadmin_privileges.created_at IS 'Record creation instant.';
COMMENT ON COLUMN sysadmin_privileges.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN sysadmin_privileges.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN sysadmin_privileges.updated_by IS 'Identifier of the actor that most recently updated the record.';

COMMENT ON TABLE organization_user_privileges IS 'Organization memberships and organization-scoped privilege grants.';
COMMENT ON COLUMN organization_user_privileges.id IS 'Application-generated organization privilege grant identifier.';
COMMENT ON COLUMN organization_user_privileges.user_id IS 'Organization user receiving the privilege.';
COMMENT ON COLUMN organization_user_privileges.organization_id IS 'Organization in which the user has the privilege.';
COMMENT ON COLUMN organization_user_privileges.privilege IS 'Privilege held by the user in the organization.';
COMMENT ON COLUMN organization_user_privileges.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN organization_user_privileges.created_at IS 'Record creation instant.';
COMMENT ON COLUMN organization_user_privileges.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN organization_user_privileges.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN organization_user_privileges.updated_by IS 'Identifier of the actor that most recently updated the record.';
