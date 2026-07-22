package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

/** Persistence-neutral invitation snapshot. */
public record InvitationSnapshot(
    Long id,
    Long organizationId,
    String invitedEmail,
    String normalizedEmail,
    OrganizationRole role,
    String tokenHash,
    InvitationStatus status,
    Instant expiresAt,
    Long acceptingUserId,
    String failureReason,
    Long version,
    Instant createdAt,
    Long createdBy,
    Instant updatedAt,
    Long updatedBy) {}
