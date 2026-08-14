package cn.tripcrm.authserver;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies database-backed third-party login during a complete application startup. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ThirdPartyLoginStartupIntegrationTest {

  private static final String AUTHORIZE_PATH = "/oauth2/authorize";
  private static final String AUTHORIZE_REDIRECT_URI =
      "http://localhost:8080/login/oauth2/code/sas";
  private static final String CODE_CHALLENGE = "0123456789012345678901234567890123456789012";
  private static final String CODE_CHALLENGE_METHOD = "S256";
  private static final String CLIENT_ID = "apigateway";
  private static final String LOCATION_HEADER = "Location";
  private static final int REDIS_PORT = 6379;
  private static final String REGISTER_PATH = "/users/register";
  private static final String RESPONSE_TYPE = "code";
  private static final String SCOPE = "openid%20profile";
  private static final String STATE = "authorize-state";
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

  @Container
  private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

  @Container
  private static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse("redis:7-alpine")).withExposedPorts(REDIS_PORT);

  private final ClientRegistrationRepository clientRegistrations;
  private final UserDetailsService users;
  private final PasswordEncoder passwordEncoder;

  @LocalServerPort private int serverPort;

  @Autowired
  ThirdPartyLoginStartupIntegrationTest(
      ClientRegistrationRepository clientRegistrations,
      UserDetailsService users,
      PasswordEncoder passwordEncoder) {
    this.clientRegistrations = clientRegistrations;
    this.users = users;
    this.passwordEncoder = passwordEncoder;
  }

  @DynamicPropertySource
  static void registerInfrastructureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add(
        "spring.data.redis.url",
        () -> "redis://" + REDIS.getHost() + ':' + REDIS.getMappedPort(REDIS_PORT));
    registry.add("spring.redis-stream.host", REDIS::getHost);
    registry.add("spring.redis-stream.port", () -> REDIS.getMappedPort(REDIS_PORT));
  }

  @Test
  void loadsDatabaseProviderAndDatabaseUsers() {
    ClientRegistration google = clientRegistrations.findByRegistrationId("google");

    assertThat(google).as("database Google registration").isNotNull();
    assertThat(google.getClientId())
        .as("database Google client ID")
        .isEqualTo("integration-google-client");
    assertSampleUsers();
  }

  @Test
  void permitsAnonymousRegistrationAndRejectsDuplicateEmail() throws Exception {
    String requestBody =
        """
        {"username":"new-member","email":"New.Member@Example.com","password":"secret-pass"}
        """;
    HttpResponse<String> created = register(requestBody);
    HttpResponse<String> duplicate =
        register(
            """
            {"username":"other-member","email":"new.member@example.com","password":"secret-pass"}
            """);

    assertThat(created.statusCode()).as("anonymous registration status").isEqualTo(201);
    assertThat(created.body())
        .as("normalized registered response")
        .contains("New.Member@Example.com");
    assertThat(duplicate.statusCode()).as("duplicate normalized email status").isEqualTo(409);
  }

  @Test
  void redirectsAnonymousAuthorizeRequestToLogin() throws Exception {
    HttpResponse<String> response = authorize();
    String redirect = response.headers().firstValue(LOCATION_HEADER).orElse("");

    assertThat(response.statusCode()).as("anonymous authorize status").isEqualTo(302);
    assertThat(redirect)
        .as("anonymous authorize redirect")
        .contains("http://localhost:" + serverPort + "/login")
        .doesNotContain("error=invalid_request", "principal");
  }

  private void assertSampleUsers() {
    var sysadmin = users.loadUserByUsername("sample-sysadmin");
    assertThat(passwordEncoder.matches("test-password", sysadmin.getPassword()))
        .as("database password authentication")
        .isTrue();
    assertThat(sysadmin.getAuthorities())
        .as("system administrator authorities")
        .extracting(Object::toString)
        .containsExactlyInAnyOrder(
            "ROLE_SYSADMIN", "SYSADMIN_SYSTEM_CONFIGURE", "SYSADMIN_USER_MANAGE");
    assertThat(users.loadUserByUsername("sample-org-user").getAuthorities())
        .as("organization user authorities")
        .extracting(Object::toString)
        .containsExactlyInAnyOrder("ROLE_ORGANIZATION_USER", "ORG_1001_ADMIN", "ORG_1002_MEMBER");
  }

  private HttpResponse<String> register(String requestBody) throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + serverPort + REGISTER_PATH))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();
    return HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> authorize() throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + serverPort + authorizePath()))
            .header("Accept", "text/html")
            .GET()
            .build();
    return HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private static String authorizePath() {
    return AUTHORIZE_PATH
        + "?response_type="
        + RESPONSE_TYPE
        + "&client_id="
        + CLIENT_ID
        + "&redirect_uri="
        + AUTHORIZE_REDIRECT_URI
        + "&scope="
        + SCOPE
        + "&state="
        + STATE
        + "&code_challenge="
        + CODE_CHALLENGE
        + "&code_challenge_method="
        + CODE_CHALLENGE_METHOD;
  }
}
