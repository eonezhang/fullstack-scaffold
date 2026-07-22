CREATE TABLE organizations (
    id bigint NOT NULL,
    name varchar(200) NOT NULL,
    slug varchar(100) NOT NULL,
    contact_email varchar(320) NOT NULL,
    description varchar(2000),
    applicant_user_id bigint NOT NULL,
    status varchar(32) NOT NULL,
    rejection_reason varchar(1000),
    failure_reason varchar(1000),
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_organizations PRIMARY KEY (id),
    CONSTRAINT ck_organizations_status CHECK (
        status IN ('PENDING_APPROVAL', 'PROVISIONING', 'APPROVED', 'REJECTED', 'PROVISIONING_FAILED')
    )
);

CREATE UNIQUE INDEX uk_organizations_active_slug
    ON organizations (slug) WHERE status <> 'REJECTED';

CREATE TABLE organization_invitations (
    id bigint NOT NULL,
    organization_id bigint NOT NULL,
    invited_email varchar(320) NOT NULL,
    normalized_email varchar(320) NOT NULL,
    role varchar(16) NOT NULL,
    token_hash varchar(64) NOT NULL,
    status varchar(32) NOT NULL,
    expires_at timestamptz NOT NULL,
    accepting_user_id bigint,
    failure_reason varchar(1000),
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_organization_invitations PRIMARY KEY (id),
    CONSTRAINT uk_organization_invitations_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_organization_invitations_role CHECK (role IN ('ADMIN', 'MEMBER')),
    CONSTRAINT ck_organization_invitations_status CHECK (
        status IN ('PENDING', 'ACCEPTING', 'ACCEPTED', 'EXPIRED', 'ACCEPTANCE_FAILED')
    )
);

CREATE INDEX idx_organization_invitations_organization_id
    ON organization_invitations (organization_id);

CREATE TABLE organization_memberships (
    id bigint NOT NULL,
    organization_id bigint NOT NULL,
    user_id bigint NOT NULL,
    role varchar(16) NOT NULL,
    active boolean NOT NULL DEFAULT true,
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

CREATE INDEX idx_organization_memberships_user_id ON organization_memberships (user_id);

CREATE TABLE integration_outbox (
    id bigint NOT NULL,
    message_id varchar(100) NOT NULL,
    message_type varchar(100) NOT NULL,
    correlation_id varchar(100) NOT NULL,
    aggregate_type varchar(50) NOT NULL,
    aggregate_id bigint NOT NULL,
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

COMMENT ON TABLE organizations IS 'Organization applications and lifecycle state.';
COMMENT ON COLUMN organizations.id IS 'Application-generated organization identifier.';
COMMENT ON COLUMN organizations.name IS 'Organization display name.';
COMMENT ON COLUMN organizations.slug IS 'URL-safe organization slug, unique while not rejected.';
COMMENT ON COLUMN organizations.contact_email IS 'Organization contact email.';
COMMENT ON COLUMN organizations.description IS 'Optional organization description.';
COMMENT ON COLUMN organizations.applicant_user_id IS 'Global user that submitted the application.';
COMMENT ON COLUMN organizations.status IS 'Current approval and provisioning lifecycle state.';
COMMENT ON COLUMN organizations.rejection_reason IS 'Required reason for application rejection.';
COMMENT ON COLUMN organizations.failure_reason IS 'Explicit auth provisioning failure code.';
COMMENT ON COLUMN organizations.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN organizations.created_at IS 'Record creation instant.';
COMMENT ON COLUMN organizations.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN organizations.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN organizations.updated_by IS 'Identifier of the actor that updated the record.';

COMMENT ON TABLE organization_invitations IS 'Single-use, expiring organization invitations.';
COMMENT ON COLUMN organization_invitations.id IS 'Application-generated invitation identifier.';
COMMENT ON COLUMN organization_invitations.organization_id IS 'Organization issuing the invitation.';
COMMENT ON COLUMN organization_invitations.invited_email IS 'Display email supplied by the administrator.';
COMMENT ON COLUMN organization_invitations.normalized_email IS 'Lowercase email used for acceptance matching.';
COMMENT ON COLUMN organization_invitations.role IS 'Requested organization role.';
COMMENT ON COLUMN organization_invitations.token_hash IS 'SHA-256 hash of the secret acceptance token.';
COMMENT ON COLUMN organization_invitations.status IS 'Current invitation acceptance lifecycle state.';
COMMENT ON COLUMN organization_invitations.expires_at IS 'Instant after which acceptance is forbidden.';
COMMENT ON COLUMN organization_invitations.accepting_user_id IS 'Matching global user accepting the invitation.';
COMMENT ON COLUMN organization_invitations.failure_reason IS 'Explicit auth membership failure code.';
COMMENT ON COLUMN organization_invitations.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN organization_invitations.created_at IS 'Record creation instant.';
COMMENT ON COLUMN organization_invitations.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN organization_invitations.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN organization_invitations.updated_by IS 'Identifier of the actor that updated the record.';

COMMENT ON TABLE organization_memberships IS 'CMS authorization projection of active auth memberships.';
COMMENT ON COLUMN organization_memberships.id IS 'Application-generated projection identifier.';
COMMENT ON COLUMN organization_memberships.organization_id IS 'Organization containing the member.';
COMMENT ON COLUMN organization_memberships.user_id IS 'Global user projected as a member.';
COMMENT ON COLUMN organization_memberships.role IS 'Projected organization role.';
COMMENT ON COLUMN organization_memberships.active IS 'Whether the projected membership is active.';
COMMENT ON COLUMN organization_memberships.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN organization_memberships.created_at IS 'Record creation instant.';
COMMENT ON COLUMN organization_memberships.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN organization_memberships.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN organization_memberships.updated_by IS 'Identifier of the actor that updated the record.';

COMMENT ON TABLE integration_outbox IS 'Transactional membership command publication queue.';
COMMENT ON COLUMN integration_outbox.id IS 'Application-generated outbox row identifier.';
COMMENT ON COLUMN integration_outbox.message_id IS 'Globally unique command message identifier.';
COMMENT ON COLUMN integration_outbox.message_type IS 'Versioned logical message type.';
COMMENT ON COLUMN integration_outbox.correlation_id IS 'Saga correlation identifier.';
COMMENT ON COLUMN integration_outbox.aggregate_type IS 'Saga aggregate type, ORGANIZATION or INVITATION.';
COMMENT ON COLUMN integration_outbox.aggregate_id IS 'Saga aggregate identifier.';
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

COMMENT ON TABLE integration_inbox IS 'Idempotency ledger for auth membership results.';
COMMENT ON COLUMN integration_inbox.id IS 'Application-generated inbox row identifier.';
COMMENT ON COLUMN integration_inbox.message_id IS 'Globally unique consumed result identifier.';
COMMENT ON COLUMN integration_inbox.message_type IS 'Versioned logical message type.';
COMMENT ON COLUMN integration_inbox.correlation_id IS 'Saga correlation identifier.';
COMMENT ON COLUMN integration_inbox.processed_at IS 'Instant when processing completed.';
COMMENT ON COLUMN integration_inbox.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN integration_inbox.created_at IS 'Record creation instant.';
COMMENT ON COLUMN integration_inbox.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN integration_inbox.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN integration_inbox.updated_by IS 'Identifier of the actor that updated the record.';
