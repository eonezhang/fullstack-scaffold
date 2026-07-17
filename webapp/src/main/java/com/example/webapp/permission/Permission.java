package com.example.webapp.permission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import cn.tripcrm.common.jpa.AbstractJpaEntity;
import cn.tripcrm.common.jpa.SnowflakeId;

@Entity
@Table(name = "app_permission")
public class Permission extends AbstractJpaEntity {
  @Id
  @SnowflakeId
  @Column(nullable = false, updatable = false)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String name;

  @Column(length = 255)
  private String description;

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
}
