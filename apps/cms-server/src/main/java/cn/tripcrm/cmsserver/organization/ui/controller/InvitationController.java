package cn.tripcrm.cmsserver.organization.ui.controller;

import java.net.URI;
import java.util.Collection;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.tripcrm.cmsserver.organization.application.dto.InvitationView;
import cn.tripcrm.cmsserver.organization.application.service.InvitationService;
import cn.tripcrm.cmsserver.organization.ui.assembler.OrganizationHttpAssembler;
import cn.tripcrm.cmsserver.organization.ui.model.AuthenticatedIdentity;
import cn.tripcrm.cmsserver.organization.ui.model.InvitationRequest;

/** Organization invitation issue and query API. */
@RestController
@RequestMapping("/organizations/{organizationId}/invitations")
public class InvitationController {

  private final InvitationService service;
  private final OrganizationHttpAssembler assembler;

  /**
   * Creates the invitation controller.
   *
   * @param service invitation use cases
   * @param assembler HTTP request assembler
   */
  public InvitationController(InvitationService service, OrganizationHttpAssembler assembler) {
    this.service = service;
    this.assembler = assembler;
  }

  /**
   * Issues an invitation as an active organization ADMIN.
   *
   * @param organizationId organization identifier
   * @param request invitation form
   * @param jwt authenticated admin token
   * @return created invitation without secret token or hash
   */
  @Operation(summary = "Invite a user to an organization")
  @ApiResponse(responseCode = "201", description = "Invitation created")
  @PostMapping
  public ResponseEntity<InvitationView> invite(
      @PathVariable Long organizationId,
      @Valid @RequestBody InvitationRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    InvitationView created =
        service.invite(
            organizationId, assembler.toCommand(request), AuthenticatedIdentity.from(jwt).userId());
    return ResponseEntity.created(
            URI.create("/organizations/" + organizationId + "/invitations/" + created.id()))
        .body(created);
  }

  /**
   * Lists organization invitations as an active ADMIN.
   *
   * @param organizationId organization identifier
   * @param jwt authenticated admin token
   * @return invitation views
   */
  @Operation(summary = "List organization invitations")
  @GetMapping
  public Collection<InvitationView> list(
      @PathVariable Long organizationId, @AuthenticationPrincipal Jwt jwt) {
    return service.list(organizationId, AuthenticatedIdentity.from(jwt).userId());
  }
}
