package com.example.webapp.user;

import java.util.Set;

import com.example.webapp.role.RoleResponse;

public record UserResponse(Long id, String username, String email, Set<RoleResponse> roles) {
  public UserResponse {
    roles = roles == null ? Set.of() : Set.copyOf(roles);
  }

  @Override
  public Set<RoleResponse> roles() {
    return Set.copyOf(roles);
  }
}
