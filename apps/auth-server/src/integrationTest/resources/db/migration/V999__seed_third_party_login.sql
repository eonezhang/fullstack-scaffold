INSERT INTO third_party_login_entries (
    id,
    registration_id,
    client_id,
    client_secret,
    client_name,
    client_authentication_method,
    authorization_grant_type,
    redirect_uri,
    scopes,
    authorization_uri,
    token_uri,
    user_info_uri,
    user_name_attribute,
    jwk_set_uri,
    issuer_uri,
    created_at,
    created_by,
    updated_at,
    updated_by
) VALUES (
    9001,
    'google',
    'integration-google-client',
    'integration-google-secret',
    'Google',
    'client_secret_basic',
    'authorization_code',
    '{baseUrl}/login/oauth2/code/{registrationId}',
    'openid,profile,email',
    'https://accounts.google.com/o/oauth2/v2/auth',
    'https://oauth2.googleapis.com/token',
    'https://openidconnect.googleapis.com/v1/userinfo',
    'sub',
    'https://www.googleapis.com/oauth2/v3/certs',
    'https://accounts.google.com',
    CURRENT_TIMESTAMP,
    0,
    CURRENT_TIMESTAMP,
    0
);

INSERT INTO users (
    id, username, email, normalized_email, password_hash, user_type, enabled,
    created_at, created_by, updated_at, updated_by
) VALUES
    (9101, 'sample-sysadmin', 'sysadmin@example.com', 'sysadmin@example.com',
        '{noop}test-password', 'SYSADMIN', true,
        CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, 0),
    (9102, 'sample-org-user', 'member@example.com', 'member@example.com',
        '{noop}test-password', 'ORGANIZATION_USER', true,
        CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, 0);

INSERT INTO sysadmin_privileges (
    id, user_id, privilege, created_at, created_by, updated_at, updated_by
) VALUES
    (9201, 9101, 'USER_MANAGE', CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, 0),
    (9202, 9101, 'SYSTEM_CONFIGURE', CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, 0);

INSERT INTO organization_memberships (
    id, user_id, organization_id, role,
    created_at, created_by, updated_at, updated_by
) VALUES
    (9301, 9102, 1001, 'ADMIN', CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, 0),
    (9302, 9102, 1002, 'MEMBER', CURRENT_TIMESTAMP, 0, CURRENT_TIMESTAMP, 0);
