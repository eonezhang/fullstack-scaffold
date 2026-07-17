package com.example.webapp.role;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.webapp.permission.Permission;
import com.example.webapp.permission.PermissionResponse;
import com.example.webapp.permission.PermissionService;

import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;

@Service
@Transactional
public class RoleService {
  private final RoleRepository roleRepository;
  private final PermissionService permissionService;

  public RoleService(RoleRepository roleRepository, PermissionService permissionService) {
    this.roleRepository = roleRepository;
    this.permissionService = permissionService;
  }

  public Page<RoleResponse> findAll(Pageable pageable) {
    return roleRepository.findAll(pageable).map(this::toResponse);
  }

  public RoleResponse findById(Long id) {
    return toResponse(getRole(id));
  }

  public RoleResponse create(RoleRequest request) {
    ensureUniqueName(request.name(), null);
    Role role = new Role();
    apply(role, request);
    return toResponse(roleRepository.save(role));
  }

  public RoleResponse update(Long id, RoleRequest request) {
    ensureUniqueName(request.name(), id);
    Role role = getRole(id);
    apply(role, request);
    return toResponse(role);
  }

  public RoleResponse assignPermissions(Long id, RoleAssignmentRequest request) {
    Role role = getRole(id);
    role.setPermissions(resolvePermissions(request.permissionIds()));
    return toResponse(role);
  }

  public void delete(Long id) {
    roleRepository.delete(getRole(id));
  }

  public Role getRole(Long id) {
    return roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role", id));
  }

  private void apply(Role role, RoleRequest request) {
    role.setName(request.name());
    role.setDescription(request.description());
    role.setPermissions(resolvePermissions(request.permissionIds()));
  }

  private Set<Permission> resolvePermissions(Set<Long> permissionIds) {
    if (permissionIds == null || permissionIds.isEmpty()) {
      return Set.of();
    }

    Set<Permission> permissions = new LinkedHashSet<>();
    for (Long permissionId : permissionIds) {
      permissions.add(permissionService.getPermission(permissionId));
    }
    return permissions;
  }

  private RoleResponse toResponse(Role role) {
    Set<PermissionResponse> permissions = new LinkedHashSet<>();
    for (Permission permission : role.getPermissions()) {
      permissions.add(permissionService.toResponse(permission));
    }

    return new RoleResponse(role.getId(), role.getName(), role.getDescription(), permissions);
  }

  private void ensureUniqueName(String name, Long id) {
    boolean exists =
        id == null
            ? roleRepository.existsByName(name)
            : roleRepository.existsByNameAndIdNot(name, id);
    if (exists) {
      throw new ConflictException("Role name '" + name + "' already exists.");
    }
  }
}
