package cn.tripcrm.cmsserver.organization.ui.controller;

import java.net.URI;
import java.util.Collection;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.tripcrm.cmsserver.organization.application.dto.OrganizationView;
import cn.tripcrm.cmsserver.organization.application.service.OrganizationService;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;
import cn.tripcrm.cmsserver.organization.ui.assembler.OrganizationHttpAssembler;
import cn.tripcrm.cmsserver.organization.ui.model.AuthenticatedIdentity;
import cn.tripcrm.cmsserver.organization.ui.model.OrganizationApplicationRequest;
import cn.tripcrm.cmsserver.organization.ui.model.RejectionRequest;

/** Resource-oriented organization lifecycle API. */
@RestController
@RequestMapping("/organizations")
public class OrganizationController {

  private final OrganizationService service;
  private final OrganizationHttpAssembler assembler;

  /**
   * Creates the organization controller.
   *
   * @param service organization use cases
   * @param assembler HTTP request assembler
   */
  public OrganizationController(OrganizationService service, OrganizationHttpAssembler assembler) {
    this.service = service;
    this.assembler = assembler;
  }

  /**
   * Submits an organization application.
   *
   * @param request validated organization form
   * @param jwt authenticated bearer token
   * @return created pending application
   */
  @Operation(summary = "Submit an organization application")
  @ApiResponse(responseCode = "201", description = "Application created")
  @PostMapping("/applications")
  public ResponseEntity<OrganizationView> apply(
      @Valid @RequestBody OrganizationApplicationRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    AuthenticatedIdentity identity = AuthenticatedIdentity.from(jwt);
    OrganizationView created = service.apply(assembler.toCommand(request), identity.userId());
    return ResponseEntity.created(URI.create("/organizations/" + created.id())).body(created);
  }

  /**
   * Lists applications for system administrators.
   *
   * @param status optional lifecycle status filter
   * @return matching applications
   */
  @Operation(summary = "List organization applications")
  @PreAuthorize("hasRole('SYSADMIN')")
  @GetMapping("/applications")
  public Collection<OrganizationView> listApplications(
      @RequestParam(required = false) OrganizationStatus status) {
    return service.list(status);
  }

  /**
   * Gets observable organization lifecycle state.
   *
   * @param id organization identifier
   * @return organization view
   */
  @Operation(summary = "Get organization lifecycle state")
  @GetMapping("/{id}")
  public OrganizationView get(@PathVariable Long id) {
    return service.get(id);
  }

  /**
   * Starts asynchronous ADMIN provisioning.
   *
   * @param id organization identifier
   * @param jwt authenticated sysadmin token
   * @return accepted provisioning state
   */
  @Operation(summary = "Approve and provision an organization")
  @ApiResponse(responseCode = "202", description = "Provisioning command accepted")
  @PreAuthorize("hasRole('SYSADMIN')")
  @PostMapping("/{id}/approval")
  public ResponseEntity<OrganizationView> approve(
      @PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
    OrganizationView view = service.approve(id, AuthenticatedIdentity.from(jwt).userId());
    return ResponseEntity.accepted().body(view);
  }

  /**
   * Rejects a pending application.
   *
   * @param id organization identifier
   * @param request required rejection reason
   * @param jwt authenticated sysadmin token
   * @return rejected organization state
   */
  @Operation(summary = "Reject an organization application")
  @PreAuthorize("hasRole('SYSADMIN')")
  @PostMapping("/{id}/rejection")
  public OrganizationView reject(
      @PathVariable Long id,
      @Valid @RequestBody RejectionRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return service.reject(id, request.reason(), AuthenticatedIdentity.from(jwt).userId());
  }
}
