package cn.tripcrm.cmsserver.organization.application.listener;

import java.time.Instant;

/** Event published when an accepted invitation should enqueue membership provisioning. */
public record InvitationMembershipRequestedEvent(
    Long invitationId, Long organizationId, Long userId, String role, Instant occurredAt) {}
