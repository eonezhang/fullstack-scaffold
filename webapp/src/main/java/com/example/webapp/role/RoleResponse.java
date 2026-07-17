package com.example.webapp.role;

import java.util.Set;

import com.example.webapp.permission.PermissionResponse;

public record RoleResponse(
    Long id, String name, String description, Set<PermissionResponse> permissions) {
  public RoleResponse {
    permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
  }

  @Override
  public Set<PermissionResponse> permissions() {
    return Set.copyOf(permissions);
  }
}
