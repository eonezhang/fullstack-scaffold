package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies projection roles never downgrade an administrator. */
class OrganizationMembershipTest {

  @Test
  void doesNotDowngradeAdminToMember() {
    Instant now = Instant.parse("2026-07-17T08:00:00Z");
    OrganizationMembership membership =
        OrganizationMembership.rehydrate(
            new MembershipSnapshot(1L, 2L, 3L, OrganizationRole.ADMIN, true, 0L, now, 3L, now, 3L));

    membership.activate(OrganizationRole.MEMBER, 3L, now.plusSeconds(1));

    assertThat(membership.snapshot().role()).as("preserved role").isEqualTo(OrganizationRole.ADMIN);
  }
}
