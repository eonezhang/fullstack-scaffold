package cn.tripcrm.cmsserver;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import cn.tripcrm.cmsserver.organization.infrastructure.messaging.RedisCommandOutboxPublisher;
import cn.tripcrm.cmsserver.organization.infrastructure.messaging.RedisMembershipResultConsumer;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies that the CMS server boots and rejects anonymous API access. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class CmsServerStartupIntegrationTest {

  private static final int REDIS_PORT = 6379;
  private static final String ORGANIZATIONS_PATH = "/organizations";
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

  @Container
  private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

  @Container
  private static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse("redis:7-alpine")).withExposedPorts(REDIS_PORT);

  @MockitoBean private RedisCommandOutboxPublisher redisCommandOutboxPublisher;
  @MockitoBean private RedisMembershipResultConsumer redisMembershipResultConsumer;

  @LocalServerPort private int serverPort;

  @DynamicPropertySource
  static void registerInfrastructureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.data.redis.host", REDIS::getHost);
    registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(REDIS_PORT));
    registry.add("spring.data.redis.password", () -> "");
  }

  @Test
  void rejectsAnonymousOrganizationRequestAfterStartup() throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + serverPort + ORGANIZATIONS_PATH))
            .GET()
            .build();

    HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(401);
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class TestJwtConfiguration {

    @Bean
    JwtDecoder jwtDecoder() {
      return token ->
          new Jwt(
              token,
              Instant.now(),
              Instant.now().plusSeconds(300),
              Map.of("alg", "none"),
              Map.of("sub", "startup-smoke", "authorities", List.of("ROLE_SYSADMIN")));
    }
  }
}
