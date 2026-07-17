package com.example.webapp;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class UserRolePermissionIntegrationTest {
  private static final String PERMISSIONS_PATH = "/api/permissions";
  private static final String ROLES_PATH = "/api/roles";
  private static final String USERS_PATH = "/api/users";
  private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
  private static final Pattern ID_PATTERN = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");

  @Container
  @SuppressWarnings("resource")
  private static final PostgreSQLContainer POSTGRES =
      new PostgreSQLContainer("postgres:16-alpine")
          .withDatabaseName("webapp")
          .withUsername("postgres")
          .withPassword("postgres");

  @LocalServerPort private int port;

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
  }

  @Test
  void createsAndAssignsUsersRolesAndPermissions() throws Exception {
    HttpResponse<String> permissionResponse =
        sendJson(
            PERMISSIONS_PATH, "POST", "{\"name\":\"user.read\",\"description\":\"Read users\"}");
    long permissionId = extractId(permissionResponse.body());
    assertCreatedEntity(permissionResponse, "\"name\" : \"user.read\"");

    HttpResponse<String> roleResponse =
        sendJson(
            ROLES_PATH,
            "POST",
            """
            {%n\
              "name": "ADMIN",%n\
              "description": "Administrator",%n\
              "permissionIds": [%s]%n\
            }%n\
            """
                .formatted(permissionId));
    long roleId = extractId(roleResponse.body());
    assertCreatedEntity(roleResponse, "\"name\" : \"ADMIN\"", "\"name\" : \"user.read\"");

    HttpResponse<String> userResponse =
        sendJson(
            USERS_PATH,
            "POST",
            """
            {%n\
              "username": "alice",%n\
              "email": "alice@example.com",%n\
              "roleIds": [%s]%n\
            }%n\
            """
                .formatted(roleId));
    long userId = extractId(userResponse.body());
    assertCreatedEntity(userResponse, "\"username\" : \"alice\"", "\"name\" : \"ADMIN\"");

    HttpResponse<String> fetchUserResponse = sendJson(USERS_PATH + "/" + userId, "GET", null);
    assertOkEntity(fetchUserResponse, "\"username\" : \"alice\"", "\"name\" : \"ADMIN\"");

    HttpResponse<String> pagedUsersResponse = sendJson(USERS_PATH + "?page=0&size=10", "GET", null);
    assertPagedUsersResponseContainsAlice(pagedUsersResponse);
  }

  @Test
  void updatesAssignmentsThroughDedicatedEndpoints() throws Exception {
    HttpResponse<String> permissionResponse =
        sendJson(
            PERMISSIONS_PATH, "POST", "{\"name\":\"role.write\",\"description\":\"Update roles\"}");
    long permissionId = extractId(permissionResponse.body());
    assertThat(permissionResponse.statusCode()).isEqualTo(201);

    HttpResponse<String> roleResponse =
        sendJson(
            ROLES_PATH,
            "POST",
            "{\"name\":\"EDITOR\",\"description\":\"Editor\",\"permissionIds\":[]}");
    long roleId = extractId(roleResponse.body());
    assertThat(roleResponse.statusCode()).isEqualTo(201);

    HttpResponse<String> userResponse =
        sendJson(
            USERS_PATH,
            "POST",
            "{\"username\":\"bob\",\"email\":\"bob@example.com\",\"roleIds\":[]}");
    long userId = extractId(userResponse.body());
    assertThat(userResponse.statusCode()).isEqualTo(201);

    HttpResponse<String> roleAssignmentResponse =
        sendJson(
            ROLES_PATH + "/" + roleId + "/permissions",
            "PUT",
            "{\"permissionIds\":[" + permissionId + "]}");
    assertThat(roleAssignmentResponse.statusCode()).isEqualTo(200);
    assertThat(roleAssignmentResponse.body()).contains("\"name\" : \"role.write\"");

    HttpResponse<String> userAssignmentResponse =
        sendJson(USERS_PATH + "/" + userId + "/roles", "PUT", "{\"roleIds\":[" + roleId + "]}");
    assertThat(userAssignmentResponse.statusCode()).isEqualTo(200);
    assertThat(userAssignmentResponse.body()).contains("\"name\" : \"EDITOR\"");
    assertThat(userAssignmentResponse.body()).contains("\"name\" : \"role.write\"");
  }

  @Test
  void rejectsDuplicateValuesWithConflictStatus() throws Exception {
    HttpResponse<String> firstPermission =
        sendJson(
            PERMISSIONS_PATH,
            "POST",
            "{\"name\":\"user.delete\",\"description\":\"Delete users\"}");
    assertThat(firstPermission.statusCode()).isEqualTo(201);

    HttpResponse<String> duplicatePermission =
        sendJson(
            PERMISSIONS_PATH,
            "POST",
            "{\"name\":\"user.delete\",\"description\":\"Duplicate permission\"}");
    assertThat(duplicatePermission.statusCode()).isEqualTo(409);
    assertThat(duplicatePermission.body()).contains("already exists");

    HttpResponse<String> firstUser =
        sendJson(
            USERS_PATH,
            "POST",
            "{\"username\":\"carol\",\"email\":\"carol@example.com\",\"roleIds\":[]}");
    assertThat(firstUser.statusCode()).isEqualTo(201);

    HttpResponse<String> duplicateUser =
        sendJson(
            USERS_PATH,
            "POST",
            "{\"username\":\"carol\",\"email\":\"carol+2@example.com\",\"roleIds\":[]}");
    assertThat(duplicateUser.statusCode()).isEqualTo(409);
    assertThat(duplicateUser.body()).contains("already exists");
  }

  private HttpResponse<String> sendJson(String path, String method, String body)
      throws IOException, InterruptedException {
    HttpRequest.Builder requestBuilder =
        HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path))
            .header("Content-Type", "application/json");

    if (body == null) {
      requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
    } else {
      requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(body));
    }

    return HTTP_CLIENT.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
  }

  private long extractId(String responseBody) {
    Matcher matcher = ID_PATTERN.matcher(responseBody);
    assertThat(matcher.find()).isTrue();
    return Long.parseLong(matcher.group(1));
  }

  private void assertCreatedEntity(HttpResponse<String> response, String... expectedFragments) {
    assertThat(response.statusCode()).isEqualTo(201);
    assertThat(response.body()).contains(expectedFragments);
  }

  private void assertOkEntity(HttpResponse<String> response, String... expectedFragments) {
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains(expectedFragments);
  }

  private void assertPagedUsersResponseContainsAlice(HttpResponse<String> response) {
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body())
        .contains("\"content\"", "\"username\" : \"alice\"", "\"pageSize\" : 10");
  }
}
