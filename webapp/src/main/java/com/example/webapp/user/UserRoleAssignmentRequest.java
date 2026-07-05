package com.example.webapp.user;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record UserRoleAssignmentRequest(@NotNull Set<Long> roleIds) {
  public UserRoleAssignmentRequest {
    roleIds = roleIds == null ? Set.of() : Set.copyOf(roleIds);
  }

  @Override
  public Set<Long> roleIds() {
    return Set.copyOf(roleIds);
  }
}
