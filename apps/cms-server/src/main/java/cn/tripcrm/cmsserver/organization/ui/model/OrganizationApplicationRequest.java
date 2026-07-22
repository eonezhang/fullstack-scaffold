package cn.tripcrm.cmsserver.organization.ui.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Organization application form. */
public record OrganizationApplicationRequest(
    @NotBlank @Size(max = 200) String name,
    @NotBlank @Size(max = 100) @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
    @NotBlank @Email @Size(max = 320) String contactEmail,
    @Size(max = 2000) String description) {}
