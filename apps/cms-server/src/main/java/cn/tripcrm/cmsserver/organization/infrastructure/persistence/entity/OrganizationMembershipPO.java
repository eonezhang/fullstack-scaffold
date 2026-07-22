package cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import cn.tripcrm.cmsserver.organization.domain.model.MembershipSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;

/** JPA persistence representation of a CMS membership projection. */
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

  @Column(nullable = false)
  private boolean active;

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
   * Creates a persistence row from a projection snapshot.
   *
   * @param snapshot projection snapshot
   * @return persistence row
   */
  @SuppressWarnings("PMD.NullAssignment")
  public static OrganizationMembershipPO fromSnapshot(MembershipSnapshot snapshot) {
    OrganizationMembershipPO membership = new OrganizationMembershipPO();
    membership.apply(snapshot);
    membership.version = null;
    return membership;
  }

  /**
   * Applies mutated projection state.
   *
   * @param snapshot projection snapshot
   */
  public void apply(MembershipSnapshot snapshot) {
    id = snapshot.id();
    organizationId = snapshot.organizationId();
    userId = snapshot.userId();
    role = snapshot.role();
    active = snapshot.active();
    version = snapshot.version();
    createdAt = snapshot.createdAt();
    createdBy = snapshot.createdBy();
    updatedAt = snapshot.updatedAt();
    updatedBy = snapshot.updatedBy();
  }

  /**
   * Converts this row to a persistence-neutral snapshot.
   *
   * @return projection snapshot
   */
  public MembershipSnapshot toSnapshot() {
    return new MembershipSnapshot(
        id,
        organizationId,
        userId,
        role,
        active,
        version,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy);
  }
}
