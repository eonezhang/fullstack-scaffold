package cn.tripcrm.authserver.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Persistence representation of an external OAuth2 or OIDC login provider. */
@Entity
@Table(name = "third_party_login_entries")
public class ThirdPartyLoginPO {

  @Id private Long id;

  @Column(name = "registration_id", nullable = false, unique = true)
  private String registrationId;

  @Column(name = "client_id", nullable = false, unique = true)
  private String clientId;

  @Column(name = "client_secret")
  private String clientSecret;

  @Column(name = "client_name", nullable = false)
  private String clientName;

  @Column(name = "client_authentication_method", nullable = false)
  private String clientAuthenticationMethod;

  @Column(name = "authorization_grant_type", nullable = false)
  private String authorizationGrantType;

  @Column(name = "redirect_uri", nullable = false)
  private String redirectUri;

  @Column(nullable = false)
  private String scopes;

  @Column(name = "authorization_uri", nullable = false)
  private String authorizationUri;

  @Column(name = "token_uri", nullable = false)
  private String tokenUri;

  @Column(name = "user_info_uri")
  private String userInfoUri;

  @Column(name = "user_name_attribute")
  private String userNameAttribute;

  @Column(name = "jwk_set_uri")
  private String jwkSetUri;

  @Column(name = "issuer_uri")
  private String issuerUri;

  @Version private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "created_by", nullable = false)
  private Long createdBy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "updated_by", nullable = false)
  private Long updatedBy;

  protected ThirdPartyLoginPO() {}

  /**
   * Returns the provider registration identifier.
   *
   * @return registration identifier
   */
  public String getRegistrationId() {
    return registrationId;
  }

  /**
   * Returns the provider-issued client identifier.
   *
   * @return client identifier
   */
  public String getClientId() {
    return clientId;
  }

  /**
   * Returns the provider-issued client secret.
   *
   * @return client secret
   */
  public String getClientSecret() {
    return clientSecret;
  }

  /**
   * Returns the display name.
   *
   * @return display name
   */
  public String getClientName() {
    return clientName;
  }

  /**
   * Returns the OAuth2 client authentication method.
   *
   * @return authentication method
   */
  public String getClientAuthenticationMethod() {
    return clientAuthenticationMethod;
  }

  /**
   * Returns the OAuth2 authorization grant type.
   *
   * @return grant type
   */
  public String getAuthorizationGrantType() {
    return authorizationGrantType;
  }

  /**
   * Returns the authorization response redirect URI.
   *
   * @return redirect URI
   */
  public String getRedirectUri() {
    return redirectUri;
  }

  /**
   * Returns the configured scopes.
   *
   * @return delimited scopes
   */
  public String getScopes() {
    return scopes;
  }

  /**
   * Returns the provider authorization endpoint.
   *
   * @return authorization endpoint
   */
  public String getAuthorizationUri() {
    return authorizationUri;
  }

  /**
   * Returns the provider token endpoint.
   *
   * @return token endpoint
   */
  public String getTokenUri() {
    return tokenUri;
  }

  /**
   * Returns the provider user-info endpoint.
   *
   * @return user-info endpoint
   */
  public String getUserInfoUri() {
    return userInfoUri;
  }

  /**
   * Returns the user-info principal attribute.
   *
   * @return principal attribute
   */
  public String getUserNameAttribute() {
    return userNameAttribute;
  }

  /**
   * Returns the provider JWK Set endpoint.
   *
   * @return JWK Set endpoint
   */
  public String getJwkSetUri() {
    return jwkSetUri;
  }

  /**
   * Returns the expected provider issuer.
   *
   * @return issuer URI
   */
  public String getIssuerUri() {
    return issuerUri;
  }
}
