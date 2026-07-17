package com.example.webapp.user;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.webapp.role.Role;
import com.example.webapp.role.RoleResponse;
import com.example.webapp.role.RoleService;

import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;

@Service
@Transactional
public class AppUserService {
  private final AppUserRepository appUserRepository;
  private final RoleService roleService;

  public AppUserService(AppUserRepository appUserRepository, RoleService roleService) {
    this.appUserRepository = appUserRepository;
    this.roleService = roleService;
  }

  public Page<UserResponse> findAll(Pageable pageable) {
    return appUserRepository.findAll(pageable).map(this::toResponse);
  }

  public UserResponse findById(Long id) {
    return toResponse(getUser(id));
  }

  public UserResponse create(UserRequest request) {
    ensureUniqueIdentity(request.username(), request.email(), null);
    AppUser appUser = new AppUser();
    apply(appUser, request);
    return toResponse(appUserRepository.save(appUser));
  }

  public UserResponse update(Long id, UserRequest request) {
    ensureUniqueIdentity(request.username(), request.email(), id);
    AppUser appUser = getUser(id);
    apply(appUser, request);
    return toResponse(appUser);
  }

  public UserResponse assignRoles(Long id, UserRoleAssignmentRequest request) {
    AppUser appUser = getUser(id);
    appUser.setRoles(resolveRoles(request.roleIds()));
    return toResponse(appUser);
  }

  public void delete(Long id) {
    appUserRepository.delete(getUser(id));
  }

  private AppUser getUser(Long id) {
    return appUserRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User", id));
  }

  private void apply(AppUser appUser, UserRequest request) {
    appUser.setUsername(request.username());
    appUser.setEmail(request.email());
    appUser.setRoles(resolveRoles(request.roleIds()));
  }

  private Set<Role> resolveRoles(Set<Long> roleIds) {
    if (roleIds == null || roleIds.isEmpty()) {
      return Set.of();
    }

    Set<Role> roles = new LinkedHashSet<>();
    for (Long roleId : roleIds) {
      roles.add(roleService.getRole(roleId));
    }
    return roles;
  }

  private UserResponse toResponse(AppUser appUser) {
    Set<RoleResponse> roles = new LinkedHashSet<>();
    for (Role role : appUser.getRoles()) {
      roles.add(roleService.findById(role.getId()));
    }

    return new UserResponse(appUser.getId(), appUser.getUsername(), appUser.getEmail(), roles);
  }

  private void ensureUniqueIdentity(String username, String email, Long id) {
    boolean usernameExists =
        id == null
            ? appUserRepository.existsByUsername(username)
            : appUserRepository.existsByUsernameAndIdNot(username, id);
    if (usernameExists) {
      throw new ConflictException("Username '" + username + "' already exists.");
    }

    boolean emailExists =
        id == null
            ? appUserRepository.existsByEmail(email)
            : appUserRepository.existsByEmailAndIdNot(email, id);
    if (emailExists) {
      throw new ConflictException("Email '" + email + "' already exists.");
    }
  }
}
