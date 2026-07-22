package cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;

/** JPA persistence representation of an organization aggregate. */
@Entity
@Table(name = "organizations")
public class OrganizationPO {

  @Id private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String slug;

  @Column(name = "contact_email", nullable = false)
  private String contactEmail;

  private String description;

  @Column(name = "applicant_user_id", nullable = false)
  private Long applicantUserId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrganizationStatus status;

  @Column(name = "rejection_reason")
  private String rejectionReason;

  @Column(name = "failure_reason")
  private String failureReason;

  @Version private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "created_by", nullable = false)
  private Long createdBy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "updated_by", nullable = false)
  private Long updatedBy;

  protected OrganizationPO() {}

  /**
   * Creates a persistence row from a domain snapshot.
   *
   * @param snapshot domain snapshot
   * @return persistence row
   */
  @SuppressWarnings("PMD.NullAssignment")
  public static OrganizationPO fromSnapshot(OrganizationSnapshot snapshot) {
    OrganizationPO organization = new OrganizationPO();
    organization.apply(snapshot);
    organization.version = null;
    return organization;
  }

  /**
   * Applies mutated aggregate state while retaining JPA identity.
   *
   * @param snapshot domain snapshot
   */
  public void apply(OrganizationSnapshot snapshot) {
    id = snapshot.id();
    name = snapshot.name();
    slug = snapshot.slug();
    contactEmail = snapshot.contactEmail();
    description = snapshot.description();
    applicantUserId = snapshot.applicantUserId();
    status = snapshot.status();
    rejectionReason = snapshot.rejectionReason();
    failureReason = snapshot.failureReason();
    version = snapshot.version();
    createdAt = snapshot.createdAt();
    createdBy = snapshot.createdBy();
    updatedAt = snapshot.updatedAt();
    updatedBy = snapshot.updatedBy();
  }

  /**
   * Converts this row to a persistence-neutral snapshot.
   *
   * @return organization snapshot
   */
  public OrganizationSnapshot toSnapshot() {
    return new OrganizationSnapshot(
        id,
        name,
        slug,
        contactEmail,
        description,
        applicantUserId,
        status,
        rejectionReason,
        failureReason,
        version,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy);
  }
}
