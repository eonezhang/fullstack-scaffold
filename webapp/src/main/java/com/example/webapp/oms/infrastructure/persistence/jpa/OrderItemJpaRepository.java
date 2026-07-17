package com.example.webapp.oms.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webapp.oms.infrastructure.persistence.entity.OrderItemPO;

public interface OrderItemJpaRepository extends JpaRepository<OrderItemPO, Long> {
  /**
   * Finds order items for an order ordered by identifier.
   *
   * @param orderId order identifier
   * @return ordered item persistence objects
   */
  List<OrderItemPO> findByOrderIdOrderByIdAsc(Long orderId);
}
