package cn.tripcrm.authserver.infrastructure.assembler;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.client.registration.ClientRegistration;

import cn.tripcrm.authserver.infrastructure.persistence.entity.ThirdPartyLoginPO;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Verifies database provider conversion to Spring Security registrations. */
class ThirdPartyClientRegistrationAssemblerTest {

  private static final String REGISTRATION_ID = "google";
  private static final String CLIENT_ID = "google-client";
  private static final String CLIENT_SECRET = "google-secret";

  @Test
  void mapsOidcProviderMetadataAndScopes() {
    ThirdPartyLoginPO provider = googleProvider();

    ClientRegistration registration =
        new ThirdPartyClientRegistrationAssembler().toClientRegistration(provider);

    assertThat(registration.getRegistrationId()).as("registration ID").isEqualTo(REGISTRATION_ID);
    assertThat(registration.getClientId()).as("client ID").isEqualTo(CLIENT_ID);
    assertThat(registration.getClientSecret()).as("client secret").isEqualTo(CLIENT_SECRET);
    assertThat(registration.getScopes())
        .as("OIDC scopes")
        .containsExactly("openid", "profile", "email");
    assertThat(registration.getProviderDetails().getAuthorizationUri())
        .as("authorization endpoint")
        .isEqualTo("https://accounts.google.com/o/oauth2/v2/auth");
    assertThat(registration.getProviderDetails().getIssuerUri())
        .as("issuer")
        .isEqualTo("https://accounts.google.com");
  }

  private ThirdPartyLoginPO googleProvider() {
    ThirdPartyLoginPO provider = mock(ThirdPartyLoginPO.class);
    when(provider.getRegistrationId()).thenReturn(REGISTRATION_ID);
    when(provider.getClientId()).thenReturn(CLIENT_ID);
    when(provider.getClientSecret()).thenReturn(CLIENT_SECRET);
    when(provider.getClientName()).thenReturn("Google");
    when(provider.getClientAuthenticationMethod()).thenReturn("client_secret_basic");
    when(provider.getAuthorizationGrantType()).thenReturn("authorization_code");
    when(provider.getRedirectUri()).thenReturn("{baseUrl}/login/oauth2/code/{registrationId}");
    when(provider.getScopes()).thenReturn("openid, profile email");
    when(provider.getAuthorizationUri()).thenReturn("https://accounts.google.com/o/oauth2/v2/auth");
    when(provider.getTokenUri()).thenReturn("https://oauth2.googleapis.com/token");
    when(provider.getUserInfoUri()).thenReturn("https://openidconnect.googleapis.com/v1/userinfo");
    when(provider.getUserNameAttribute()).thenReturn("sub");
    when(provider.getJwkSetUri()).thenReturn("https://www.googleapis.com/oauth2/v3/certs");
    when(provider.getIssuerUri()).thenReturn("https://accounts.google.com");
    return provider;
  }
}
