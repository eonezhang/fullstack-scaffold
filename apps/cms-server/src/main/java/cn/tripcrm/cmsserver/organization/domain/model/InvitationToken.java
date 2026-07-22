package cn.tripcrm.cmsserver.organization.domain.model;

/** Secret invitation token and its persistable one-way hash. */
public record InvitationToken(String rawToken, String tokenHash) {}
