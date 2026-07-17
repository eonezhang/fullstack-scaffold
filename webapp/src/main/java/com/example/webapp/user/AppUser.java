package com.example.webapp.user;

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

import com.example.webapp.role.Role;

import cn.tripcrm.common.jpa.AbstractJpaEntity;
import cn.tripcrm.common.jpa.SnowflakeId;

@Entity
@Table(name = "app_user")
public class AppUser extends AbstractJpaEntity {
  @Id
  @SnowflakeId
  @Column(nullable = false, updatable = false)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String username;

  @Column(nullable = false, unique = true, length = 200)
  private String email;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "app_user_role",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles = new LinkedHashSet<>();

  public Long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public Set<Role> getRoles() {
    return Set.copyOf(roles);
  }

  public void setRoles(Set<Role> roles) {
    this.roles = new LinkedHashSet<>(roles);
  }
}
