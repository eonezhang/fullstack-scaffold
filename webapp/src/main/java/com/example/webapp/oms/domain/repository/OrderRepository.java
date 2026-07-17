package com.example.webapp.oms.domain.repository;

import java.util.Optional;

import com.example.webapp.oms.domain.model.Order;

public interface OrderRepository {
  /**
   * Saves an order aggregate.
   *
   * @param order order aggregate
   * @return persisted order aggregate
   */
  Order save(Order order);

  /**
   * Finds an order aggregate by identifier.
   *
   * @param id order identifier
   * @return order aggregate when present
   */
  Optional<Order> findById(Long id);

  /**
   * Checks whether a payment exists for the transaction identifier.
   *
   * @param transactionId payment transaction identifier
   * @return true when a payment already exists
   */
  boolean existsPaymentByTransactionId(String transactionId);
}
