CREATE TABLE oauth2_registered_client (
    id varchar(100) NOT NULL,
    client_id varchar(100) NOT NULL,
    client_id_issued_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    client_secret varchar(200),
    client_secret_expires_at timestamptz,
    client_name varchar(200) NOT NULL,
    client_authentication_methods varchar(1000) NOT NULL,
    authorization_grant_types varchar(1000) NOT NULL,
    redirect_uris varchar(1000),
    post_logout_redirect_uris varchar(1000),
    scopes varchar(1000) NOT NULL,
    client_settings varchar(2000) NOT NULL,
    token_settings varchar(2000) NOT NULL,
    CONSTRAINT pk_oauth2_registered_client PRIMARY KEY (id),
    CONSTRAINT uk_oauth2_registered_client_client_id UNIQUE (client_id)
);

CREATE TABLE oauth2_authorization (
    id varchar(100) NOT NULL,
    registered_client_id varchar(100) NOT NULL,
    principal_name varchar(200) NOT NULL,
    authorization_grant_type varchar(100) NOT NULL,
    authorized_scopes varchar(1000),
    attributes text,
    state varchar(500),
    authorization_code_value text,
    authorization_code_issued_at timestamptz,
    authorization_code_expires_at timestamptz,
    authorization_code_metadata text,
    access_token_value text,
    access_token_issued_at timestamptz,
    access_token_expires_at timestamptz,
    access_token_metadata text,
    access_token_type varchar(100),
    access_token_scopes varchar(1000),
    oidc_id_token_value text,
    oidc_id_token_issued_at timestamptz,
    oidc_id_token_expires_at timestamptz,
    oidc_id_token_metadata text,
    refresh_token_value text,
    refresh_token_issued_at timestamptz,
    refresh_token_expires_at timestamptz,
    refresh_token_metadata text,
    user_code_value text,
    user_code_issued_at timestamptz,
    user_code_expires_at timestamptz,
    user_code_metadata text,
    device_code_value text,
    device_code_issued_at timestamptz,
    device_code_expires_at timestamptz,
    device_code_metadata text,
    CONSTRAINT pk_oauth2_authorization PRIMARY KEY (id)
);

CREATE TABLE oauth2_authorization_consent (
    registered_client_id varchar(100) NOT NULL,
    principal_name varchar(200) NOT NULL,
    authorities varchar(1000) NOT NULL,
    CONSTRAINT pk_oauth2_authorization_consent PRIMARY KEY (registered_client_id, principal_name)
);

COMMENT ON TABLE oauth2_registered_client IS 'Registered OAuth2 and OIDC clients.';
COMMENT ON TABLE oauth2_authorization IS 'Persisted authorization codes, access tokens, refresh tokens, and revocation state.';
COMMENT ON TABLE oauth2_authorization_consent IS 'Granted OAuth2 and OIDC client consents.';

COMMENT ON COLUMN oauth2_registered_client.id IS 'Internal authorization server client identifier.';
COMMENT ON COLUMN oauth2_registered_client.client_id IS 'Public OAuth2 client identifier.';
COMMENT ON COLUMN oauth2_registered_client.client_id_issued_at IS 'Instant when the client identifier was issued.';
COMMENT ON COLUMN oauth2_registered_client.client_secret IS 'Encoded OAuth2 client secret.';
COMMENT ON COLUMN oauth2_registered_client.client_secret_expires_at IS 'Instant when the client secret expires.';
COMMENT ON COLUMN oauth2_registered_client.client_name IS 'Human-readable client name.';
COMMENT ON COLUMN oauth2_registered_client.client_authentication_methods IS 'Allowed client authentication methods.';
COMMENT ON COLUMN oauth2_registered_client.authorization_grant_types IS 'Allowed OAuth2 grant types.';
COMMENT ON COLUMN oauth2_registered_client.redirect_uris IS 'Allowed authorization-code redirect URIs.';
COMMENT ON COLUMN oauth2_registered_client.post_logout_redirect_uris IS 'Allowed post-logout redirect URIs.';
COMMENT ON COLUMN oauth2_registered_client.scopes IS 'Allowed OAuth2 and OIDC scopes.';
COMMENT ON COLUMN oauth2_registered_client.client_settings IS 'Serialized client settings.';
COMMENT ON COLUMN oauth2_registered_client.token_settings IS 'Serialized token settings.';

COMMENT ON COLUMN oauth2_authorization.id IS 'Internal authorization identifier.';
COMMENT ON COLUMN oauth2_authorization.registered_client_id IS 'Registered client identifier.';
COMMENT ON COLUMN oauth2_authorization.principal_name IS 'Authenticated user principal name.';
COMMENT ON COLUMN oauth2_authorization.authorization_grant_type IS 'Grant type used for this authorization.';
COMMENT ON COLUMN oauth2_authorization.authorized_scopes IS 'Scopes granted to the principal.';
COMMENT ON COLUMN oauth2_authorization.attributes IS 'Serialized authorization attributes.';
COMMENT ON COLUMN oauth2_authorization.state IS 'Authorization request state value.';
COMMENT ON COLUMN oauth2_authorization.authorization_code_value IS 'Persisted authorization code value.';
COMMENT ON COLUMN oauth2_authorization.authorization_code_issued_at IS 'Authorization code issue instant.';
COMMENT ON COLUMN oauth2_authorization.authorization_code_expires_at IS 'Authorization code expiry instant.';
COMMENT ON COLUMN oauth2_authorization.authorization_code_metadata IS 'Authorization code metadata.';
COMMENT ON COLUMN oauth2_authorization.access_token_value IS 'Persisted access token value.';
COMMENT ON COLUMN oauth2_authorization.access_token_issued_at IS 'Access token issue instant.';
COMMENT ON COLUMN oauth2_authorization.access_token_expires_at IS 'Access token expiry instant.';
COMMENT ON COLUMN oauth2_authorization.access_token_metadata IS 'Access token metadata.';
COMMENT ON COLUMN oauth2_authorization.access_token_type IS 'Access token type.';
COMMENT ON COLUMN oauth2_authorization.access_token_scopes IS 'Scopes encoded in the access token.';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_value IS 'Persisted OIDC ID token value.';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_issued_at IS 'ID token issue instant.';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_expires_at IS 'ID token expiry instant.';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_metadata IS 'ID token metadata.';
COMMENT ON COLUMN oauth2_authorization.refresh_token_value IS 'Persisted refresh token value.';
COMMENT ON COLUMN oauth2_authorization.refresh_token_issued_at IS 'Refresh token issue instant.';
COMMENT ON COLUMN oauth2_authorization.refresh_token_expires_at IS 'Refresh token expiry instant.';
COMMENT ON COLUMN oauth2_authorization.refresh_token_metadata IS 'Refresh token metadata.';
COMMENT ON COLUMN oauth2_authorization.user_code_value IS 'Persisted device user code value.';
COMMENT ON COLUMN oauth2_authorization.user_code_issued_at IS 'Device user code issue instant.';
COMMENT ON COLUMN oauth2_authorization.user_code_expires_at IS 'Device user code expiry instant.';
COMMENT ON COLUMN oauth2_authorization.user_code_metadata IS 'Device user code metadata.';
COMMENT ON COLUMN oauth2_authorization.device_code_value IS 'Persisted device code value.';
COMMENT ON COLUMN oauth2_authorization.device_code_issued_at IS 'Device code issue instant.';
COMMENT ON COLUMN oauth2_authorization.device_code_expires_at IS 'Device code expiry instant.';
COMMENT ON COLUMN oauth2_authorization.device_code_metadata IS 'Device code metadata.';

COMMENT ON COLUMN oauth2_authorization_consent.registered_client_id IS 'Registered client identifier.';
COMMENT ON COLUMN oauth2_authorization_consent.principal_name IS 'Authenticated user principal name.';
COMMENT ON COLUMN oauth2_authorization_consent.authorities IS 'Serialized granted authorities.';
