package com.example.webapp.oms.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.repository.OrderRepository;
import com.example.webapp.oms.infrastructure.assembler.OrderPersistenceAssembler;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderPO;
import com.example.webapp.oms.infrastructure.persistence.jpa.OrderJpaRepository;
import com.example.webapp.oms.infrastructure.persistence.jpa.PaymentJpaRepository;

@Repository
public class OrderPersistenceAdapter implements OrderRepository {
  private final OrderJpaRepository orderJpaRepository;
  private final PaymentJpaRepository paymentJpaRepository;
  private final OrderPersistenceAssembler assembler;
  private final OrderPersistenceRelations relations;

  /**
   * Creates an order persistence adapter.
   *
   * @param orderJpaRepository order JPA repository
   * @param paymentJpaRepository payment JPA repository
   * @param assembler assembler for domain and persistence objects
   * @param relations helper for child persistence relations
   */
  public OrderPersistenceAdapter(
      OrderJpaRepository orderJpaRepository,
      PaymentJpaRepository paymentJpaRepository,
      OrderPersistenceAssembler assembler,
      OrderPersistenceRelations relations) {
    this.orderJpaRepository = orderJpaRepository;
    this.paymentJpaRepository = paymentJpaRepository;
    this.assembler = assembler;
    this.relations = relations;
  }

  /**
   * Saves an order aggregate.
   *
   * @param order order aggregate
   * @return persisted order aggregate
   */
  @Override
  public Order save(Order order) {
    OrderPO orderPO =
        orderJpaRepository
            .findById(order.getId())
            .map(existingOrderPO -> assembler.updateOrderPO(order, existingOrderPO))
            .orElseGet(() -> assembler.toOrderPO(order));
    orderJpaRepository.save(orderPO);

    relations.saveNewItems(order);
    relations.saveNewPayments(order);
    return findById(order.getId()).orElseThrow();
  }

  /**
   * Finds an order aggregate by identifier.
   *
   * @param id order identifier
   * @return order aggregate when present
   */
  @Override
  public Optional<Order> findById(Long id) {
    return orderJpaRepository.findById(id).map(relations::toOrder);
  }

  /**
   * Checks whether a payment transaction has already been saved.
   *
   * @param transactionId payment transaction identifier
   * @return true when a payment exists for the transaction
   */
  @Override
  public boolean existsPaymentByTransactionId(String transactionId) {
    return paymentJpaRepository.existsByTransactionId(transactionId);
  }
}
