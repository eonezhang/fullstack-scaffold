package cn.tripcrm.apigateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import static org.assertj.core.api.Assertions.assertThat;

class GatewaySecurityConfigurationTest {

  private static final String ORGANIZATION_APPLICATIONS_PATH = "/organizations/applications";
  private static final String TOOL_PAGE_PATH = "/tool";
  private static final String USER_REGISTRATION_PATH = "/users/register";

  @Test
  void protectsOrganizationApplicationPost() {
    assertThat(matches(HttpMethod.POST, ORGANIZATION_APPLICATIONS_PATH)).isTrue();
  }

  @Test
  void doesNotProtectSafeGetRequest() {
    assertThat(matches(HttpMethod.GET, ORGANIZATION_APPLICATIONS_PATH)).isFalse();
  }

  @Test
  void exemptsPublicUserRegistrationPost() {
    assertThat(matches(HttpMethod.POST, USER_REGISTRATION_PATH)).isFalse();
  }

  @Test
  void doesNotProtectToolPageGetRequest() {
    assertThat(matches(HttpMethod.GET, TOOL_PAGE_PATH)).isFalse();
  }

  private static boolean matches(HttpMethod method, String path) {
    MockServerWebExchange exchange =
        MockServerWebExchange.from(MockServerHttpRequest.method(method, path));
    return Boolean.TRUE.equals(
        GatewaySecurityConfiguration.csrfProtectionMatcher()
            .matches(exchange)
            .map(result -> result.isMatch())
            .block());
  }
}
