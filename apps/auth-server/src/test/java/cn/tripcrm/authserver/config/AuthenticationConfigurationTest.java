package cn.tripcrm.authserver.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Verifies the required API gateway client registration. */
class AuthenticationConfigurationTest {

  private static final String CLIENT_ID = "apigateway";
  private static final String CLIENT_SECRET = "apisecret";

  @Test
  void registersApiGatewayClientWithRefreshTokens() throws Exception {
    RegisteredClientRepository repository = mock(RegisteredClientRepository.class);
    PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    when(repository.findByClientId(CLIENT_ID)).thenReturn(null);
    when(passwordEncoder.encode(CLIENT_SECRET)).thenReturn("{bcrypt}encoded-secret");

    new AuthenticationConfiguration().testClientRegistration(repository, passwordEncoder).run();

    var clientCaptor = org.mockito.ArgumentCaptor.forClass(RegisteredClient.class);
    verify(repository).save(clientCaptor.capture());
    RegisteredClient client = clientCaptor.getValue();

    assertThat(client.getClientId()).isEqualTo(CLIENT_ID);
    assertThat(client.getClientSecret()).isEqualTo("{bcrypt}encoded-secret");
    assertThat(client.getAuthorizationGrantTypes())
        .contains(AuthorizationGrantType.AUTHORIZATION_CODE, AuthorizationGrantType.REFRESH_TOKEN);
  }
}
