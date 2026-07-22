package cn.tripcrm.authserver.infrastructure.config;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.client.registration.ClientRegistration;

import cn.tripcrm.authserver.infrastructure.assembler.ThirdPartyClientRegistrationAssembler;
import cn.tripcrm.authserver.infrastructure.persistence.entity.ThirdPartyLoginPO;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.ThirdPartyLoginJpaRepository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Verifies startup validation of database-backed client registrations. */
class DatabaseClientRegistrationRepositoryTest {

  private static final String DUPLICATE_CLIENT_ID = "shared-client-id";

  @Test
  void rejectsDuplicateClientIdsAtStartup() {
    ThirdPartyLoginJpaRepository repository = mock(ThirdPartyLoginJpaRepository.class);
    ThirdPartyClientRegistrationAssembler assembler =
        mock(ThirdPartyClientRegistrationAssembler.class);
    ThirdPartyLoginPO firstProvider = mock(ThirdPartyLoginPO.class);
    ThirdPartyLoginPO secondProvider = mock(ThirdPartyLoginPO.class);
    when(repository.findAllByOrderByRegistrationIdAsc())
        .thenReturn(List.of(firstProvider, secondProvider));
    when(assembler.toClientRegistration(firstProvider)).thenReturn(clientRegistration("first"));
    when(assembler.toClientRegistration(secondProvider)).thenReturn(clientRegistration("second"));

    DatabaseClientRegistrationRepository registrations =
        new DatabaseClientRegistrationRepository(repository, assembler);

    assertThatThrownBy(registrations::loadRegistrations)
        .as("duplicate provider client IDs")
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Duplicate third-party login client ID: " + DUPLICATE_CLIENT_ID);
  }

  private ClientRegistration clientRegistration(String registrationId) {
    return ClientRegistration.withRegistrationId(registrationId)
        .clientId(DUPLICATE_CLIENT_ID)
        .clientSecret("secret")
        .clientAuthenticationMethod(
            org.springframework.security.oauth2.core.ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
        .authorizationGrantType(
            org.springframework.security.oauth2.core.AuthorizationGrantType.AUTHORIZATION_CODE)
        .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
        .scope("profile")
        .authorizationUri("https://provider.example/authorize")
        .tokenUri("https://provider.example/token")
        .userInfoUri("https://provider.example/userinfo")
        .userNameAttributeName("id")
        .clientName(registrationId)
        .build();
  }
}
