package cn.tripcrm.cmsserver.organization.application.dto;

/** Organization application input. */
public record ApplyOrganizationCommand(
    String name, String slug, String contactEmail, String description) {}
