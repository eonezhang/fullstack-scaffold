package cn.tripcrm.authserver.ui.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Public user registration request. */
public record RegisterUserRequest(
    @NotBlank @Size(max = 100) String username,
    @NotBlank @Email @Size(max = 320) String email,
    @NotBlank @Size(min = 8, max = 200) String password) {}
