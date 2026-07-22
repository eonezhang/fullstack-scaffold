package cn.tripcrm.authserver.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.authserver.infrastructure.persistence.entity.ThirdPartyLoginPO;

/** Provides persistence access to external login provider registrations. */
public interface ThirdPartyLoginJpaRepository extends JpaRepository<ThirdPartyLoginPO, Long> {

  /**
   * Finds all providers in deterministic registration order.
   *
   * @return provider records
   */
  List<ThirdPartyLoginPO> findAllByOrderByRegistrationIdAsc();
}
