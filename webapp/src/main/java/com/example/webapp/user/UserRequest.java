package com.example.webapp.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UserRequest(
    @NotBlank @Size(max = 100) String username,
    @NotBlank @Email @Size(max = 200) String email,
    Set<Long> roleIds) {
  public UserRequest {
    roleIds = roleIds == null ? Set.of() : Set.copyOf(roleIds);
  }

  @Override
  public Set<Long> roleIds() {
    return Set.copyOf(roleIds);
  }
}
