package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

/** Persistence-neutral snapshot of an organization aggregate. */
public record OrganizationSnapshot(
    Long id,
    String name,
    String slug,
    String contactEmail,
    String description,
    Long applicantUserId,
    OrganizationStatus status,
    String rejectionReason,
    String failureReason,
    Long version,
    Instant createdAt,
    Long createdBy,
    Instant updatedAt,
    Long updatedBy) {}
