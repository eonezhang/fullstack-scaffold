package cn.tripcrm.authserver.infrastructure.security;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.model.UserType;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies durable OAuth authorization JSON for the custom Spring Security principal. */
class AuthenticatedUserPrincipalJsonTest {

  private static final Long USER_ID = 42L;

  @Test
  void roundTripsPrincipalFromAuthorizationAttributes() {
    JsonMapper mapper = OAuth2AuthorizationServiceConfiguration.authorizationJsonMapper();
    AuthenticatedUserPrincipal principal =
        new AuthenticatedUserPrincipal(
            new LoginUser(
                USER_ID,
                "sample-user",
                "sample@example.com",
                "{noop}password",
                UserType.SYSADMIN,
                true,
                Set.of("ROLE_SYSADMIN", "SYSADMIN_USER_MANAGE")));
    Map<String, Object> attributes = new LinkedHashMap<>();
    attributes.put(Principal.class.getName(), principal);
    attributes.put("metadata.token.claims", Map.of("user_id", USER_ID));

    String json = mapper.writeValueAsString(attributes);
    Map<String, Object> restored = mapper.readValue(json, authorizationAttributesType(mapper));

    assertThat(restored.get(Principal.class.getName()))
        .isInstanceOfSatisfying(
            AuthenticatedUserPrincipal.class,
            restoredPrincipal -> {
              assertThat(restoredPrincipal.getUserId()).isEqualTo(USER_ID);
              assertThat(restoredPrincipal.getUsername()).isEqualTo("sample-user");
              assertThat(restoredPrincipal.getEmail()).isEqualTo("sample@example.com");
              assertThat(restoredPrincipal.getUserType()).isEqualTo(UserType.SYSADMIN);
              assertThat(restoredPrincipal.isEnabled()).isTrue();
              assertThat(restoredPrincipal.getAuthorities())
                  .extracting("authority")
                  .containsExactlyInAnyOrder("ROLE_SYSADMIN", "SYSADMIN_USER_MANAGE");
            });
    assertThat(restored)
        .extractingByKey("metadata.token.claims")
        .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
        .containsEntry("user_id", USER_ID);
  }

  private JavaType authorizationAttributesType(JsonMapper mapper) {
    ParameterizedTypeReference<Map<String, Object>> typeReference =
        new ParameterizedTypeReference<>() {};
    return mapper.getTypeFactory().constructType(typeReference.getType());
  }
}
