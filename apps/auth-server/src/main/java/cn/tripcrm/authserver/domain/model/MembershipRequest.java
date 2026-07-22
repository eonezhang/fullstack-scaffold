package cn.tripcrm.authserver.domain.model;

/** Idempotent request to ensure an authoritative organization role. */
public record MembershipRequest(
    String messageId,
    String correlationId,
    Long organizationId,
    Long userId,
    OrganizationRole role) {}
