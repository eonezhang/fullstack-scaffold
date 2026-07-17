package com.example.webapp.role;

import java.util.Set;

import jakarta.validation.constraints.NotNull;

public record RoleAssignmentRequest(@NotNull Set<Long> permissionIds) {
  public RoleAssignmentRequest {
    permissionIds = permissionIds == null ? Set.of() : Set.copyOf(permissionIds);
  }

  @Override
  public Set<Long> permissionIds() {
    return Set.copyOf(permissionIds);
  }
}
