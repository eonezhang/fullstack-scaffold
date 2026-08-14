package cn.tripcrm.apigateway;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies that the API gateway boots and serves its login entrypoint. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ApiGatewayStartupIntegrationTest {

  private static final int REDIS_PORT = 6379;
  private static final String LOGIN_PATH = "/login";
  private static final String REDIS_IMAGE = "redis:7-alpine";
  private static final String TOOL_HTML_PATH = "/tool.html";
  private static final String TOOL_PAGE_PATH = "/tool";
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

  @Container
  private static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse(REDIS_IMAGE)).withExposedPorts(REDIS_PORT);

  @LocalServerPort private int serverPort;

  @DynamicPropertySource
  static void registerRedisProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.redis.host", REDIS::getHost);
    registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(REDIS_PORT));
    registry.add("spring.data.redis.password", () -> "");
  }

  @Test
  void servesDefaultLoginPageAfterStartup() throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + serverPort + LOGIN_PATH))
            .GET()
            .build();
    HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains("/oauth2/authorization/sas");
  }

  @Test
  void redirectsAnonymousToolPageToLoginAfterStartup() throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + serverPort + TOOL_PAGE_PATH))
            .GET()
            .build();
    HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(302);
    assertThat(response.headers().firstValue("Location")).contains("/oauth2/authorization/sas");
  }

  @Test
  void redirectsAnonymousToolHtmlAssetToLoginAfterStartup() throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + serverPort + TOOL_HTML_PATH))
            .GET()
            .build();
    HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(302);
    assertThat(response.headers().firstValue("Location")).contains("/oauth2/authorization/sas");
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class TestOAuth2Configuration {

    @Bean
    ReactiveClientRegistrationRepository clientRegistrationRepository() {
      ClientRegistration registration =
          ClientRegistration.withRegistrationId("sas")
              .clientId("gateway-client")
              .clientSecret("gateway-secret")
              .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
              .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
              .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
              .scope("openid", "profile")
              .authorizationUri("http://localhost/oauth2/authorize")
              .tokenUri("http://localhost/oauth2/token")
              .jwkSetUri("http://localhost/oauth2/jwks")
              .issuerUri("http://localhost")
              .userNameAttributeName("sub")
              .clientName("Spring Authorization Server")
              .build();
      return new InMemoryReactiveClientRegistrationRepository(registration);
    }
  }
}
