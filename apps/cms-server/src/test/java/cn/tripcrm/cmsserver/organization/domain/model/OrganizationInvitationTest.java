package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import cn.tripcrm.cmsserver.organization.domain.exception.OrganizationStateException;
import cn.tripcrm.common.exception.BadRequestException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Verifies invitation expiry, identity matching, retry, and single-use behavior. */
class OrganizationInvitationTest {

  private static final Instant NOW = Instant.parse("2026-07-17T08:00:00Z");
  private static final String MEMBER_EMAIL = "member@example.com";

  @Test
  void requiresMatchingNormalizedEmail() {
    OrganizationInvitation invitation = invitation();

    assertThatThrownBy(() -> invitation.beginAcceptance(8L, "other@example.com", NOW))
        .as("mismatched email")
        .isInstanceOf(BadRequestException.class);

    invitation.beginAcceptance(8L, "MEMBER@EXAMPLE.COM", NOW);
    assertThat(invitation.snapshot().status())
        .as("accepting state")
        .isEqualTo(InvitationStatus.ACCEPTING);
  }

  @Test
  void expiresAndCannotBeReusedAfterAcceptance() {
    OrganizationInvitation expired = invitation();
    assertThatThrownBy(
            () -> expired.beginAcceptance(8L, MEMBER_EMAIL, NOW.plusSeconds(8L * 86_400L)))
        .as("expired invitation")
        .isInstanceOf(OrganizationStateException.class);
    assertThat(expired.snapshot().status()).as("expired state").isEqualTo(InvitationStatus.EXPIRED);

    OrganizationInvitation accepted = invitation();
    accepted.beginAcceptance(8L, MEMBER_EMAIL, NOW);
    accepted.completeAcceptance(NOW.plusSeconds(1));
    assertThatThrownBy(() -> accepted.beginAcceptance(8L, MEMBER_EMAIL, NOW.plusSeconds(2)))
        .as("single-use invitation")
        .isInstanceOf(OrganizationStateException.class);
  }

  private static OrganizationInvitation invitation() {
    return OrganizationInvitation.issue(
        new InvitationSnapshot(
            2L,
            1L,
            "Member@Example.com",
            MEMBER_EMAIL,
            OrganizationRole.MEMBER,
            "abc123",
            InvitationStatus.PENDING,
            NOW.plusSeconds(7L * 86_400L),
            null,
            null,
            0L,
            NOW,
            42L,
            NOW,
            42L));
  }
}
