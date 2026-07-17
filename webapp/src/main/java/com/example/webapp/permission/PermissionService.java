package com.example.webapp.permission;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;

@Service
@Transactional
public class PermissionService {
  private final PermissionRepository permissionRepository;

  public PermissionService(PermissionRepository permissionRepository) {
    this.permissionRepository = permissionRepository;
  }

  public Page<PermissionResponse> findAll(Pageable pageable) {
    return permissionRepository.findAll(pageable).map(this::toResponse);
  }

  public PermissionResponse findById(Long id) {
    return toResponse(getPermission(id));
  }

  public PermissionResponse create(PermissionRequest request) {
    ensureUniqueName(request.name(), null);
    Permission permission = new Permission();
    apply(permission, request);
    return toResponse(permissionRepository.save(permission));
  }

  public PermissionResponse update(Long id, PermissionRequest request) {
    ensureUniqueName(request.name(), id);
    Permission permission = getPermission(id);
    apply(permission, request);
    return toResponse(permission);
  }

  public void delete(Long id) {
    permissionRepository.delete(getPermission(id));
  }

  public Permission getPermission(Long id) {
    return permissionRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Permission", id));
  }

  public PermissionResponse toResponse(Permission permission) {
    return new PermissionResponse(
        permission.getId(), permission.getName(), permission.getDescription());
  }

  private void ensureUniqueName(String name, Long id) {
    boolean exists =
        id == null
            ? permissionRepository.existsByName(name)
            : permissionRepository.existsByNameAndIdNot(name, id);
    if (exists) {
      throw new ConflictException("Permission name '" + name + "' already exists.");
    }
  }

  private static void apply(Permission permission, PermissionRequest request) {
    permission.setName(request.name());
    permission.setDescription(request.description());
  }
}
