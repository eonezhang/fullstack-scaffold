package cn.tripcrm.cmsserver.organization.ui.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Required organization rejection reason. */
public record RejectionRequest(@NotBlank @Size(max = 1000) String reason) {}
