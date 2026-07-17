package com.example.webapp.oms.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.model.OrderItem;
import com.example.webapp.oms.domain.model.Payment;
import com.example.webapp.oms.infrastructure.assembler.OrderPersistenceAssembler;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderItemPO;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderPO;
import com.example.webapp.oms.infrastructure.persistence.entity.PaymentPO;
import com.example.webapp.oms.infrastructure.persistence.jpa.OrderItemJpaRepository;
import com.example.webapp.oms.infrastructure.persistence.jpa.PaymentJpaRepository;

@Component
public class OrderPersistenceRelations {
  private final OrderItemJpaRepository orderItemJpaRepository;
  private final PaymentJpaRepository paymentJpaRepository;
  private final OrderPersistenceAssembler assembler;

  /**
   * Creates a relation persistence helper.
   *
   * @param orderItemJpaRepository order-item JPA repository
   * @param paymentJpaRepository payment JPA repository
   * @param assembler assembler for domain and persistence objects
   */
  public OrderPersistenceRelations(
      OrderItemJpaRepository orderItemJpaRepository,
      PaymentJpaRepository paymentJpaRepository,
      OrderPersistenceAssembler assembler) {
    this.orderItemJpaRepository = orderItemJpaRepository;
    this.paymentJpaRepository = paymentJpaRepository;
    this.assembler = assembler;
  }

  /**
   * Saves order items that are not yet persisted.
   *
   * @param order order aggregate
   */
  public void saveNewItems(Order order) {
    for (OrderItem item : order.getItems()) {
      if (!orderItemJpaRepository.existsById(item.getId())) {
        OrderItemPO itemPO = assembler.toOrderItemPO(order.getId(), item);
        orderItemJpaRepository.save(itemPO);
      }
    }
  }

  /**
   * Saves payments that are not yet persisted.
   *
   * @param order order aggregate
   */
  public void saveNewPayments(Order order) {
    for (Payment payment : order.getPayments()) {
      if (!paymentJpaRepository.existsById(payment.getId())) {
        PaymentPO paymentPO = assembler.toPaymentPO(order.getId(), payment);
        paymentJpaRepository.save(paymentPO);
      }
    }
  }

  /**
   * Loads order relations and converts a persistence object into a domain aggregate.
   *
   * @param orderPO order persistence object
   * @return domain order aggregate
   */
  public Order toOrder(OrderPO orderPO) {
    List<OrderItemPO> items = orderItemJpaRepository.findByOrderIdOrderByIdAsc(orderPO.getId());
    List<PaymentPO> payments = paymentJpaRepository.findByOrderIdOrderByIdAsc(orderPO.getId());
    return assembler.toOrder(orderPO, items, payments);
  }
}
