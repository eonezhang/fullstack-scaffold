package cn.tripcrm.cmsserver.organization.application.listener;

/** Event published when a committed invitation should trigger an email send. */
public record InvitationEmailRequestedEvent(
    String email, String organizationName, String acceptanceLink) {}
