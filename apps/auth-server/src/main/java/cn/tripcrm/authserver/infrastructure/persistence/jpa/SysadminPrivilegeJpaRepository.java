package cn.tripcrm.authserver.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.authserver.infrastructure.persistence.entity.SysadminPrivilegePO;

/** Provides persistence access to a system administrator's global privileges. */
public interface SysadminPrivilegeJpaRepository extends JpaRepository<SysadminPrivilegePO, Long> {

  /**
   * Loads all global privileges for a user.
   *
   * @param userId user identifier
   * @return privilege grants
   */
  List<SysadminPrivilegePO> findAllByUserId(Long userId);
}
