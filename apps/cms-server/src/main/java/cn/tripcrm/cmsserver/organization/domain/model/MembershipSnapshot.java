package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

/** Persistence-neutral membership projection snapshot. */
public record MembershipSnapshot(
    Long id,
    Long organizationId,
    Long userId,
    OrganizationRole role,
    boolean active,
    Long version,
    Instant createdAt,
    Long createdBy,
    Instant updatedAt,
    Long updatedBy) {}
