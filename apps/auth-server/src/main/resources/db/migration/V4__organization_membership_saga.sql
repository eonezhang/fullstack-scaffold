ALTER TABLE users ADD COLUMN email varchar(320);
ALTER TABLE users ADD COLUMN normalized_email varchar(320);

UPDATE users
SET email = lower(username) || '+' || id || '@legacy.local',
    normalized_email = lower(username) || '+' || id || '@legacy.local';

ALTER TABLE users ALTER COLUMN email SET NOT NULL;
ALTER TABLE users ALTER COLUMN normalized_email SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT uk_users_email UNIQUE (email);
ALTER TABLE users ADD CONSTRAINT uk_users_normalized_email UNIQUE (normalized_email);

CREATE TABLE organization_memberships (
    id bigint NOT NULL,
    organization_id bigint NOT NULL,
    user_id bigint NOT NULL,
    role varchar(16) NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_organization_memberships PRIMARY KEY (id),
    CONSTRAINT uk_organization_memberships_organization_id_user_id
        UNIQUE (organization_id, user_id),
    CONSTRAINT ck_organization_memberships_role CHECK (role IN ('ADMIN', 'MEMBER'))
);

INSERT INTO organization_memberships (
    id, organization_id, user_id, role, version, created_at, created_by, updated_at, updated_by
)
SELECT min(id), organization_id, user_id,
       CASE WHEN bool_or(upper(privilege) = 'ADMIN' OR upper(privilege) LIKE '%ADMIN%')
            THEN 'ADMIN' ELSE 'MEMBER' END,
       0, min(created_at), min(created_by), max(updated_at), max(updated_by)
FROM organization_user_privileges
GROUP BY organization_id, user_id;

DROP TABLE organization_user_privileges;

CREATE INDEX idx_organization_memberships_user_id ON organization_memberships (user_id);
CREATE INDEX idx_organization_memberships_organization_id ON organization_memberships (organization_id);

CREATE TABLE integration_inbox (
    id bigint NOT NULL,
    message_id varchar(100) NOT NULL,
    message_type varchar(100) NOT NULL,
    correlation_id varchar(100) NOT NULL,
    processed_at timestamptz NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_integration_inbox PRIMARY KEY (id),
    CONSTRAINT uk_integration_inbox_message_id UNIQUE (message_id)
);

CREATE TABLE integration_outbox (
    id bigint NOT NULL,
    message_id varchar(100) NOT NULL,
    message_type varchar(100) NOT NULL,
    correlation_id varchar(100) NOT NULL,
    payload jsonb NOT NULL,
    status varchar(16) NOT NULL DEFAULT 'PENDING',
    attempt_count integer NOT NULL DEFAULT 0,
    next_attempt_at timestamptz NOT NULL,
    published_at timestamptz,
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_integration_outbox PRIMARY KEY (id),
    CONSTRAINT uk_integration_outbox_message_id UNIQUE (message_id),
    CONSTRAINT ck_integration_outbox_status CHECK (status IN ('PENDING', 'PUBLISHED'))
);

CREATE INDEX idx_integration_outbox_delivery
    ON integration_outbox (status, next_attempt_at);

COMMENT ON COLUMN users.email IS 'Display email address associated with the account.';
COMMENT ON COLUMN users.normalized_email IS 'Lowercase email used for identity matching and uniqueness.';

COMMENT ON TABLE organization_memberships IS 'Authoritative organization role for each user.';
COMMENT ON COLUMN organization_memberships.id IS 'Application-generated membership identifier.';
COMMENT ON COLUMN organization_memberships.organization_id IS 'Organization owning the membership.';
COMMENT ON COLUMN organization_memberships.user_id IS 'Enabled global user receiving the role.';
COMMENT ON COLUMN organization_memberships.role IS 'Organization role, ADMIN or MEMBER.';
COMMENT ON COLUMN organization_memberships.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN organization_memberships.created_at IS 'Record creation instant.';
COMMENT ON COLUMN organization_memberships.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN organization_memberships.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN organization_memberships.updated_by IS 'Identifier of the actor that updated the record.';

COMMENT ON TABLE integration_inbox IS 'Idempotency ledger for consumed integration messages.';
COMMENT ON COLUMN integration_inbox.id IS 'Application-generated inbox row identifier.';
COMMENT ON COLUMN integration_inbox.message_id IS 'Globally unique consumed message identifier.';
COMMENT ON COLUMN integration_inbox.message_type IS 'Versioned logical message type.';
COMMENT ON COLUMN integration_inbox.correlation_id IS 'Saga correlation identifier.';
COMMENT ON COLUMN integration_inbox.processed_at IS 'Instant when processing completed.';
COMMENT ON COLUMN integration_inbox.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN integration_inbox.created_at IS 'Record creation instant.';
COMMENT ON COLUMN integration_inbox.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN integration_inbox.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN integration_inbox.updated_by IS 'Identifier of the actor that updated the record.';

COMMENT ON TABLE integration_outbox IS 'Transactional queue of membership results awaiting publication.';
COMMENT ON COLUMN integration_outbox.id IS 'Application-generated outbox row identifier.';
COMMENT ON COLUMN integration_outbox.message_id IS 'Globally unique result message identifier.';
COMMENT ON COLUMN integration_outbox.message_type IS 'Versioned logical message type.';
COMMENT ON COLUMN integration_outbox.correlation_id IS 'Saga correlation identifier.';
COMMENT ON COLUMN integration_outbox.payload IS 'Versioned JSON integration envelope.';
COMMENT ON COLUMN integration_outbox.status IS 'Delivery state, PENDING or PUBLISHED.';
COMMENT ON COLUMN integration_outbox.attempt_count IS 'Number of publication attempts.';
COMMENT ON COLUMN integration_outbox.next_attempt_at IS 'Earliest instant for the next bounded retry.';
COMMENT ON COLUMN integration_outbox.published_at IS 'Instant of successful stream publication.';
COMMENT ON COLUMN integration_outbox.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN integration_outbox.created_at IS 'Record creation instant.';
COMMENT ON COLUMN integration_outbox.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN integration_outbox.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN integration_outbox.updated_by IS 'Identifier of the actor that updated the record.';
