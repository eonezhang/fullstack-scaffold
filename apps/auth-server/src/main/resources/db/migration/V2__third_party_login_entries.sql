CREATE TABLE third_party_login_entries (
    id bigint NOT NULL,
    registration_id varchar(100) NOT NULL,
    client_id varchar(200) NOT NULL,
    client_secret varchar(500),
    client_name varchar(200) NOT NULL,
    client_authentication_method varchar(100) NOT NULL DEFAULT 'client_secret_basic',
    authorization_grant_type varchar(100) NOT NULL DEFAULT 'authorization_code',
    redirect_uri varchar(500) NOT NULL DEFAULT '{baseUrl}/login/oauth2/code/{registrationId}',
    scopes varchar(1000) NOT NULL,
    authorization_uri varchar(1000) NOT NULL,
    token_uri varchar(1000) NOT NULL,
    user_info_uri varchar(1000),
    user_name_attribute varchar(100),
    jwk_set_uri varchar(1000),
    issuer_uri varchar(1000),
    version bigint NOT NULL DEFAULT 0,
    created_at timestamptz NOT NULL,
    created_by bigint NOT NULL,
    updated_at timestamptz NOT NULL,
    updated_by bigint NOT NULL,
    CONSTRAINT pk_third_party_login_entries PRIMARY KEY (id),
    CONSTRAINT uk_third_party_login_entries_registration_id UNIQUE (registration_id),
    CONSTRAINT uk_third_party_login_entries_client_id UNIQUE (client_id)
);

COMMENT ON TABLE third_party_login_entries IS 'OAuth2 and OIDC identity-provider registrations loaded by the authorization server.';
COMMENT ON COLUMN third_party_login_entries.id IS 'Application-generated registration record identifier.';
COMMENT ON COLUMN third_party_login_entries.registration_id IS 'Unique provider registration identifier used in login URLs.';
COMMENT ON COLUMN third_party_login_entries.client_id IS 'Unique client identifier issued by the external identity provider.';
COMMENT ON COLUMN third_party_login_entries.client_secret IS 'Client secret issued by the external identity provider.';
COMMENT ON COLUMN third_party_login_entries.client_name IS 'Human-readable identity-provider name displayed on login pages.';
COMMENT ON COLUMN third_party_login_entries.client_authentication_method IS 'OAuth2 client authentication method.';
COMMENT ON COLUMN third_party_login_entries.authorization_grant_type IS 'OAuth2 authorization grant type.';
COMMENT ON COLUMN third_party_login_entries.redirect_uri IS 'Authorization response redirect URI template.';
COMMENT ON COLUMN third_party_login_entries.scopes IS 'Comma or whitespace separated OAuth2 and OIDC scopes.';
COMMENT ON COLUMN third_party_login_entries.authorization_uri IS 'External provider authorization endpoint.';
COMMENT ON COLUMN third_party_login_entries.token_uri IS 'External provider token endpoint.';
COMMENT ON COLUMN third_party_login_entries.user_info_uri IS 'External provider user-info endpoint.';
COMMENT ON COLUMN third_party_login_entries.user_name_attribute IS 'User-info claim used as the principal name.';
COMMENT ON COLUMN third_party_login_entries.jwk_set_uri IS 'External provider JSON Web Key Set endpoint.';
COMMENT ON COLUMN third_party_login_entries.issuer_uri IS 'Expected OpenID Connect issuer URI.';
COMMENT ON COLUMN third_party_login_entries.version IS 'Optimistic-lock version.';
COMMENT ON COLUMN third_party_login_entries.created_at IS 'Record creation instant.';
COMMENT ON COLUMN third_party_login_entries.created_by IS 'Identifier of the actor that created the record.';
COMMENT ON COLUMN third_party_login_entries.updated_at IS 'Most recent record update instant.';
COMMENT ON COLUMN third_party_login_entries.updated_by IS 'Identifier of the actor that most recently updated the record.';
