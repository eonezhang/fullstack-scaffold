package cn.tripcrm.cmsserver.organization.ui.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.tripcrm.cmsserver.organization.application.dto.InvitationView;
import cn.tripcrm.cmsserver.organization.application.service.InvitationService;
import cn.tripcrm.cmsserver.organization.ui.model.AuthenticatedIdentity;

/** Authenticated invitation acceptance API. */
@RestController
@RequestMapping("/organization-invitations")
public class InvitationAcceptanceController {

  private final InvitationService service;

  /**
   * Creates the acceptance controller.
   *
   * @param service invitation use cases
   */
  public InvitationAcceptanceController(InvitationService service) {
    this.service = service;
  }

  /**
   * Begins asynchronous acceptance for a matching JWT email.
   *
   * @param token secret invitation token
   * @param jwt authenticated matching user token
   * @return accepted invitation state
   */
  @Operation(summary = "Accept an organization invitation")
  @ApiResponse(responseCode = "202", description = "Membership command accepted")
  @PostMapping("/{token}/acceptance")
  public ResponseEntity<InvitationView> accept(
      @PathVariable String token, @AuthenticationPrincipal Jwt jwt) {
    AuthenticatedIdentity identity = AuthenticatedIdentity.from(jwt);
    return ResponseEntity.accepted()
        .body(service.accept(token, identity.userId(), identity.email()));
  }
}
