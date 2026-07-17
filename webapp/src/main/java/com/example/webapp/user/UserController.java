package com.example.webapp.user;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final AppUserService appUserService;

  public UserController(AppUserService appUserService) {
    this.appUserService = appUserService;
  }

  @GetMapping
  public Page<UserResponse> findAll(@PageableDefault(sort = "id") Pageable pageable) {
    return appUserService.findAll(pageable);
  }

  @GetMapping("/{id}")
  public UserResponse findById(@PathVariable Long id) {
    return appUserService.findById(id);
  }

  @PostMapping
  public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(appUserService.create(request));
  }

  @PutMapping("/{id}")
  public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
    return appUserService.update(id, request);
  }

  @PutMapping("/{id}/roles")
  public UserResponse assignRoles(
      @PathVariable Long id, @Valid @RequestBody UserRoleAssignmentRequest request) {
    return appUserService.assignRoles(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    appUserService.delete(id);
  }
}
