package com.example.webapp.role;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import com.example.webapp.permission.Permission;

import cn.tripcrm.common.jpa.AbstractJpaEntity;
import cn.tripcrm.common.jpa.SnowflakeId;

@Entity
@Table(name = "app_role")
public class Role extends AbstractJpaEntity {
  @Id
  @SnowflakeId
  @Column(nullable = false, updatable = false)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String name;

  @Column(length = 255)
  private String description;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "app_role_permission",
      joinColumns = @JoinColumn(name = "role_id"),
      inverseJoinColumns = @JoinColumn(name = "permission_id"))
  private Set<Permission> permissions = new LinkedHashSet<>();

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Set<Permission> getPermissions() {
    return Set.copyOf(permissions);
  }

  public void setPermissions(Set<Permission> permissions) {
    this.permissions = new LinkedHashSet<>(permissions);
  }
}
