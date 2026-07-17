package com.example.webapp.role;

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
@RequestMapping("/api/roles")
public class RoleController {
  private final RoleService roleService;

  public RoleController(RoleService roleService) {
    this.roleService = roleService;
  }

  @GetMapping
  public Page<RoleResponse> findAll(@PageableDefault(sort = "id") Pageable pageable) {
    return roleService.findAll(pageable);
  }

  @GetMapping("/{id}")
  public RoleResponse findById(@PathVariable Long id) {
    return roleService.findById(id);
  }

  @PostMapping
  public ResponseEntity<RoleResponse> create(@Valid @RequestBody RoleRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(roleService.create(request));
  }

  @PutMapping("/{id}")
  public RoleResponse update(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
    return roleService.update(id, request);
  }

  @PutMapping("/{id}/permissions")
  public RoleResponse assignPermissions(
      @PathVariable Long id, @Valid @RequestBody RoleAssignmentRequest request) {
    return roleService.assignPermissions(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    roleService.delete(id);
  }
}
