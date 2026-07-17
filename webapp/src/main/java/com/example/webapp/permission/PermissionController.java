package com.example.webapp.permission;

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
@RequestMapping("/api/permissions")
public class PermissionController {
  private final PermissionService permissionService;

  public PermissionController(PermissionService permissionService) {
    this.permissionService = permissionService;
  }

  @GetMapping
  public Page<PermissionResponse> findAll(@PageableDefault(sort = "id") Pageable pageable) {
    return permissionService.findAll(pageable);
  }

  @GetMapping("/{id}")
  public PermissionResponse findById(@PathVariable Long id) {
    return permissionService.findById(id);
  }

  @PostMapping
  public ResponseEntity<PermissionResponse> create(@Valid @RequestBody PermissionRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(permissionService.create(request));
  }

  @PutMapping("/{id}")
  public PermissionResponse update(
      @PathVariable Long id, @Valid @RequestBody PermissionRequest request) {
    return permissionService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    permissionService.delete(id);
  }
}
