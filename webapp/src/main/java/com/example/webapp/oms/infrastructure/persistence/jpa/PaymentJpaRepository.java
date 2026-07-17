package com.example.webapp.oms.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webapp.oms.infrastructure.persistence.entity.PaymentPO;

public interface PaymentJpaRepository extends JpaRepository<PaymentPO, Long> {
  /**
   * Finds payments for an order ordered by identifier.
   *
   * @param orderId order identifier
   * @return ordered payment persistence objects
   */
  List<PaymentPO> findByOrderIdOrderByIdAsc(Long orderId);

  /**
   * Checks whether a payment exists for the transaction identifier.
   *
   * @param transactionId payment transaction identifier
   * @return true when a payment already exists
   */
  boolean existsByTransactionId(String transactionId);
}
