package cn.tripcrm.authserver.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import cn.tripcrm.authserver.domain.model.OrganizationRole;

/** Persistence representation of one authoritative organization membership. */
@Entity
@Table(name = "organization_memberships")
public class OrganizationMembershipPO {

  @Id private Long id;

  @Column(name = "organization_id", nullable = false)
  private Long organizationId;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrganizationRole role;

  @Version private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "created_by", nullable = false)
  private Long createdBy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "updated_by", nullable = false)
  private Long updatedBy;

  protected OrganizationMembershipPO() {}

  /**
   * Creates a membership.
   *
   * @param id membership identifier
   * @param organizationId organization identifier
   * @param userId user identifier
   * @param role requested role
   * @return new membership row
   */
  public static OrganizationMembershipPO create(
      Long id, Long organizationId, Long userId, OrganizationRole role) {
    OrganizationMembershipPO membership = new OrganizationMembershipPO();
    Instant now = Instant.now();
    membership.id = id;
    membership.organizationId = organizationId;
    membership.userId = userId;
    membership.role = role;
    membership.createdAt = now;
    membership.createdBy = userId;
    membership.updatedAt = now;
    membership.updatedBy = userId;
    return membership;
  }

  /**
   * Upgrades this membership without ever downgrading ADMIN.
   *
   * @param requestedRole requested role
   */
  public void ensureRole(OrganizationRole requestedRole) {
    if (requestedRole == OrganizationRole.ADMIN && role != OrganizationRole.ADMIN) {
      role = OrganizationRole.ADMIN;
      updatedAt = Instant.now();
      updatedBy = userId;
    }
  }

  /**
   * @return organization identifier
   */
  public Long getOrganizationId() {
    return organizationId;
  }

  /**
   * @return member user identifier
   */
  public Long getUserId() {
    return userId;
  }

  /**
   * @return authoritative role
   */
  public OrganizationRole getRole() {
    return role;
  }
}
