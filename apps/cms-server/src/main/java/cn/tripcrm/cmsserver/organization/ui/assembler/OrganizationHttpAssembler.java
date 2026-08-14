package cn.tripcrm.cmsserver.organization.ui.assembler;

import org.springframework.stereotype.Component;

import cn.tripcrm.cmsserver.organization.application.dto.ApplyOrganizationCommand;
import cn.tripcrm.cmsserver.organization.application.dto.CreateInvitationCommand;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;
import cn.tripcrm.cmsserver.organization.ui.model.InvitationRequest;
import cn.tripcrm.cmsserver.organization.ui.model.OrganizationApplicationRequest;

/** Converts validated organization HTTP requests to application commands. */
@Component
public class OrganizationHttpAssembler {

  /**
   * Converts an application request.
   *
   * @param request organization form
   * @return application command
   */
  public ApplyOrganizationCommand toCommand(OrganizationApplicationRequest request) {
    return new ApplyOrganizationCommand(
        request.name(), request.slug(), request.contactEmail(), request.description());
  }

  /**
   * Converts an invitation request.
   *
   * @param request invitation form
   * @return invitation command
   */
  public CreateInvitationCommand toCommand(InvitationRequest request) {
    return new CreateInvitationCommand(request.email(), OrganizationRole.MEMBER);
  }
}
