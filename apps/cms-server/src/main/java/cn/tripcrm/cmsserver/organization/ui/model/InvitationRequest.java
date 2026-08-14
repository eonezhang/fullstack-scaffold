package cn.tripcrm.cmsserver.organization.ui.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;

/** Organization invitation form. */
public record InvitationRequest(
    @NotBlank @Email @Size(max = 320) String email, @Null OrganizationRole role) {}
