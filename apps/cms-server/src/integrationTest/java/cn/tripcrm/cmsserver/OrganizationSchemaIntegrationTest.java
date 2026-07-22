package cn.tripcrm.cmsserver;

import java.util.Map;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Verifies CMS Flyway constraints against the supported PostgreSQL version. */
@Testcontainers
class OrganizationSchemaIntegrationTest {

  private static final long NOW_ACTOR = 42L;

  @Container
  private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

  private static JdbcTemplate jdbc;

  @BeforeAll
  static void migrateSchema() {
    DriverManagerDataSource dataSource =
        new DriverManagerDataSource(
            POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load().migrate();
    jdbc = new JdbcTemplate(dataSource);
  }

  @Test
  void allowsRejectedSlugReuseButRejectsTwoActiveOrganizations() {
    insertOrganization(1L, "shared-slug", "REJECTED");
    insertOrganization(2L, "shared-slug", "PENDING_APPROVAL");

    assertThatThrownBy(() -> insertOrganization(3L, "shared-slug", "APPROVED"))
        .as("active slug uniqueness")
        .isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
  }

  @Test
  void storesOnlyFixedLengthInvitationTokenHashes() {
    String hash = "a".repeat(64);
    jdbc.update(
        """
        insert into organization_invitations
          (id, organization_id, invited_email, normalized_email, role, token_hash, status,
           expires_at, version, created_at, created_by, updated_at, updated_by)
        values (10, 2, 'Member@Example.com', 'member@example.com', 'MEMBER', ?, 'PENDING',
                now() + interval '7 days', 0, now(), ?, now(), ?)
        """,
        hash,
        NOW_ACTOR,
        NOW_ACTOR);

    Map<String, Object> stored =
        jdbc.queryForMap(
            "select token_hash, normalized_email from organization_invitations where id = 10");
    assertThat(stored.get("token_hash")).as("stored token hash").isEqualTo(hash);
    assertThat(stored.get("normalized_email"))
        .as("normalized invitation email")
        .isEqualTo("member@example.com");
  }

  private static void insertOrganization(long id, String slug, String status) {
    jdbc.update(
        """
        insert into organizations
          (id, name, slug, contact_email, applicant_user_id, status, version,
           created_at, created_by, updated_at, updated_by)
        values (?, 'Example', ?, 'owner@example.com', ?, ?, 0, now(), ?, now(), ?)
        """,
        id,
        slug,
        NOW_ACTOR,
        status,
        NOW_ACTOR,
        NOW_ACTOR);
  }
}
