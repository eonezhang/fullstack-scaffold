package cn.tripcrm.authserver.ui.controller;

import java.net.URI;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.tripcrm.authserver.application.dto.RegisteredUserView;
import cn.tripcrm.authserver.application.service.UserRegistrationService;
import cn.tripcrm.authserver.ui.assembler.UserRegistrationAssembler;
import cn.tripcrm.authserver.ui.model.RegisterUserRequest;

/** Exposes public global-user registration. */
@RestController
@RequestMapping("/users")
public class UserRegistrationController {

  private final UserRegistrationService service;
  private final UserRegistrationAssembler assembler;

  /**
   * Creates the registration controller.
   *
   * @param service registration use case
   * @param assembler request assembler
   */
  public UserRegistrationController(
      UserRegistrationService service, UserRegistrationAssembler assembler) {
    this.service = service;
    this.assembler = assembler;
  }

  /**
   * Registers an enabled organization user.
   *
   * @param request validated registration input
   * @return created account response
   */
  @Operation(summary = "Register a global organization user")
  @ApiResponse(responseCode = "201", description = "Account created")
  @ApiResponse(responseCode = "409", description = "Username or email already exists")
  @PostMapping("/register")
  public ResponseEntity<RegisteredUserView> register(
      @Valid @RequestBody RegisterUserRequest request) {
    RegisteredUserView registered = service.register(assembler.toCommand(request));
    return ResponseEntity.created(URI.create("/users/" + registered.id())).body(registered);
  }
}
