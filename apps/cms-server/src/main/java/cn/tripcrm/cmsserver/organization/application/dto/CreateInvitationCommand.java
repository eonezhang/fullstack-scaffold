package cn.tripcrm.cmsserver.organization.application.dto;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;

/** Invitation creation input. */
public record CreateInvitationCommand(String email, OrganizationRole role) {}
