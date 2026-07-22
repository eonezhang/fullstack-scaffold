package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;

/** Active CMS projection of an authoritative auth membership. */
public final class OrganizationMembership {

  private final Long id;
  private final Long organizationId;
  private final Long userId;
  private final Instant createdAt;
  private final Long createdBy;
  private OrganizationRole role;
  private boolean active;
  private final Long version;
  private Instant updatedAt;
  private Long updatedBy;

  private OrganizationMembership(MembershipSnapshot snapshot) {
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
   * Creates or rehydrates a projection.
   *
   * @param snapshot membership snapshot
   * @return membership projection
   */
  public static OrganizationMembership rehydrate(MembershipSnapshot snapshot) {
    return new OrganizationMembership(snapshot);
  }

  /**
   * Ensures an active role without downgrading ADMIN.
   *
   * @param requestedRole confirmed auth role
   * @param actorId processing user identifier
   * @param now update instant
   */
  public void activate(OrganizationRole requestedRole, Long actorId, Instant now) {
    if (role != OrganizationRole.ADMIN || requestedRole == OrganizationRole.ADMIN) {
      role = requestedRole;
    }
    active = true;
    updatedAt = now;
    updatedBy = actorId;
  }

  /**
   * Captures current projection state.
   *
   * @return immutable membership snapshot
   */
  public MembershipSnapshot snapshot() {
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
