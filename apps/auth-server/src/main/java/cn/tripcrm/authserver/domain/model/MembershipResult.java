package cn.tripcrm.authserver.domain.model;

/** Result of ensuring an authoritative membership. */
public record MembershipResult(
    String correlationId,
    Long organizationId,
    Long userId,
    OrganizationRole role,
    boolean success,
    String errorCode,
    boolean duplicate) {}
