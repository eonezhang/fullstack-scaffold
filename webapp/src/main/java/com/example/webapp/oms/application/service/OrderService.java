package com.example.webapp.oms.application.service;

import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.example.webapp.oms.application.assembler.OrderApplicationAssembler;
import com.example.webapp.oms.application.dto.OrderView;
import com.example.webapp.oms.application.dto.PaymentCommand;
import com.example.webapp.oms.application.dto.PlaceOrderCommand;
import com.example.webapp.oms.domain.exception.PaymentAlreadyProcessedException;
import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.model.OrderItem;
import com.example.webapp.oms.domain.model.Payment;
import com.example.webapp.oms.domain.repository.OrderRepository;

import cn.tripcrm.common.events.Events;
import cn.tripcrm.common.id.SnowflakeIdGenerator;

@Service
@Transactional
public class OrderService {
  private final OrderRepository orderRepository;
  private final OrderLookup orderLookup;
  private final OrderApplicationAssembler assembler;
  private final SnowflakeIdGenerator idGenerator;

  /**
   * Creates an order service.
   *
   * @param orderRepository repository used to persist and load orders
   * @param orderLookup helper used to load orders
   * @param assembler assembler used for DTO and domain object conversions
   */
  public OrderService(
      OrderRepository orderRepository,
      OrderLookup orderLookup,
      OrderApplicationAssembler assembler) {
    this.orderRepository = orderRepository;
    this.orderLookup = orderLookup;
    this.assembler = assembler;
    this.idGenerator = SnowflakeIdGenerator.systemDefault();
  }

  /**
   * Places a new order.
   *
   * @param command order placement command
   * @return placed order view
   */
  @Events(clearContextBefore = true)
  public OrderView placeOrder(PlaceOrderCommand command) {
    List<OrderItem> items =
        command.items().stream()
            .map(item -> assembler.toOrderItem(idGenerator.nextId(), item))
            .toList();
    Order order =
        Order.placeOrder(idGenerator.nextId(), command.customerId(), command.currency(), items);
    return assembler.toView(orderRepository.save(order));
  }

  /**
   * Processes a payment for an existing order.
   *
   * @param orderId order identifier
   * @param command payment command
   * @return paid order view
   */
  @Events(clearContextBefore = true)
  public OrderView processPayment(Long orderId, PaymentCommand command) {
    if (orderRepository.existsPaymentByTransactionId(command.transactionId())) {
      throw new PaymentAlreadyProcessedException(command.transactionId());
    }

    Order order = orderLookup.getOrder(orderId);
    Payment payment =
        Payment.process(
            idGenerator.nextId(),
            command.amount(),
            command.currency(),
            command.method(),
            command.transactionId());
    order.processPayment(payment);
    return assembler.toView(orderRepository.save(order));
  }

  /**
   * Finds an order by identifier.
   *
   * @param orderId order identifier
   * @return order view
   */
  public OrderView findById(Long orderId) {
    return assembler.toView(orderLookup.getOrder(orderId));
  }
}
