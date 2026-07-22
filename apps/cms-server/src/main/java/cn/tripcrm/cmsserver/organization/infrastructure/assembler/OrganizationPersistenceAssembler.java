package cn.tripcrm.cmsserver.organization.infrastructure.assembler;

import org.springframework.stereotype.Component;

import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationInvitation;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationMembership;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity.OrganizationInvitationPO;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity.OrganizationMembershipPO;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity.OrganizationPO;

/** Converts organization-domain aggregates and persistence rows. */
@Component
public class OrganizationPersistenceAssembler {

  /**
   * Converts an organization row to its aggregate.
   *
   * @param row persistence row
   * @return organization aggregate
   */
  public Organization toDomain(OrganizationPO row) {
    return Organization.rehydrate(row.toSnapshot());
  }

  /**
   * Creates an organization row.
   *
   * @param aggregate organization aggregate
   * @return persistence row
   */
  public OrganizationPO toPersistence(Organization aggregate) {
    return OrganizationPO.fromSnapshot(aggregate.snapshot());
  }

  /**
   * Converts an invitation row to its aggregate.
   *
   * @param row persistence row
   * @return invitation aggregate
   */
  public OrganizationInvitation toDomain(OrganizationInvitationPO row) {
    return OrganizationInvitation.rehydrate(row.toSnapshot());
  }

  /**
   * Creates an invitation row.
   *
   * @param aggregate invitation aggregate
   * @return persistence row
   */
  public OrganizationInvitationPO toPersistence(OrganizationInvitation aggregate) {
    return OrganizationInvitationPO.fromSnapshot(aggregate.snapshot());
  }

  /**
   * Converts a membership row to its projection.
   *
   * @param row persistence row
   * @return membership projection
   */
  public OrganizationMembership toDomain(OrganizationMembershipPO row) {
    return OrganizationMembership.rehydrate(row.toSnapshot());
  }

  /**
   * Creates a membership row.
   *
   * @param aggregate membership projection
   * @return persistence row
   */
  public OrganizationMembershipPO toPersistence(OrganizationMembership aggregate) {
    return OrganizationMembershipPO.fromSnapshot(aggregate.snapshot());
  }
}
