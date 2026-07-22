package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import cn.tripcrm.cmsserver.organization.domain.exception.OrganizationStateException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Verifies organization lifecycle invariants. */
class OrganizationTest {

  private static final Instant NOW = Instant.parse("2026-07-17T08:00:00Z");

  @Test
  void approvesThroughExplicitProvisioning() {
    Organization organization = application();

    organization.beginProvisioning(9L, NOW.plusSeconds(1));
    assertThat(organization.snapshot().status())
        .as("intermediate status")
        .isEqualTo(OrganizationStatus.PROVISIONING);

    organization.completeProvisioning(42L, NOW.plusSeconds(2));
    assertThat(organization.snapshot().status())
        .as("completed status")
        .isEqualTo(OrganizationStatus.APPROVED);
  }

  @Test
  void explicitFailureCanBeRetried() {
    Organization organization = application();
    organization.beginProvisioning(9L, NOW.plusSeconds(1));
    organization.failProvisioning("USER_DISABLED", 9L, NOW.plusSeconds(2));

    organization.beginProvisioning(9L, NOW.plusSeconds(3));

    assertThat(organization.snapshot().status())
        .as("retried status")
        .isEqualTo(OrganizationStatus.PROVISIONING);
    assertThat(organization.snapshot().failureReason()).as("cleared failure").isNull();
  }

  @Test
  void rejectedApplicationIsImmutable() {
    Organization organization = application();
    organization.reject("Incomplete details", 9L, NOW.plusSeconds(1));

    assertThatThrownBy(() -> organization.beginProvisioning(9L, NOW.plusSeconds(2)))
        .as("rejected approval")
        .isInstanceOf(OrganizationStateException.class);
  }

  private static Organization application() {
    return Organization.apply(1L, "Example", "example-org", "owner@example.com", null, 42L, NOW);
  }
}
