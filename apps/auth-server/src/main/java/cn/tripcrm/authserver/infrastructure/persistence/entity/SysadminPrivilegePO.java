package cn.tripcrm.authserver.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Persistence representation of a global system administrator privilege. */
@Entity
@Table(name = "sysadmin_privileges")
public class SysadminPrivilegePO {

  @Id private Long id;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(nullable = false)
  private String privilege;

  @Version private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "created_by", nullable = false)
  private Long createdBy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "updated_by", nullable = false)
  private Long updatedBy;

  protected SysadminPrivilegePO() {}

  /**
   * @return global privilege name
   */
  public String getPrivilege() {
    return privilege;
  }
}
