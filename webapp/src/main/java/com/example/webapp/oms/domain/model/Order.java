package com.example.webapp.oms.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.example.webapp.oms.domain.event.OrderPlaced;
import com.example.webapp.oms.domain.event.PaymentProcessed;
import com.example.webapp.oms.domain.exception.OrderDomainException;

import cn.tripcrm.common.events.DomainEventPublisher;

public class Order {
  private Long id;
  private Long customerId;
  private OrderStatus status;
  private BigDecimal totalAmount;
  private String currency;
  private List<OrderItem> items = new ArrayList<>();
  private List<Payment> payments = new ArrayList<>();

  public Order() {}

  public Order(
      Long id,
      Long customerId,
      OrderStatus status,
      BigDecimal totalAmount,
      String currency,
      List<OrderItem> items,
      List<Payment> payments) {
    this.id = id;
    this.customerId = customerId;
    this.status = status;
    this.totalAmount = totalAmount;
    this.currency = currency;
    this.items = new ArrayList<>(items);
    this.payments = new ArrayList<>(payments);
  }

  /**
   * Creates a newly placed order aggregate.
   *
   * @param id order identifier
   * @param customerId customer identifier
   * @param currency order currency
   * @param items order items
   * @return placed order aggregate
   */
  public static Order placeOrder(Long id, Long customerId, String currency, List<OrderItem> items) {
    Order order = new Order();
    order.place(id, customerId, currency, items);
    return order;
  }

  public void place(Long id, Long customerId, String currency, List<OrderItem> items) {
    if (status != null) {
      throw new OrderDomainException("Order has already been placed.");
    }
    if (customerId == null || customerId <= 0) {
      throw new OrderDomainException("Customer ID is required.");
    }
    if (items == null || items.isEmpty()) {
      throw new OrderDomainException("Order must contain at least one item.");
    }

    BigDecimal totalAmount =
        items.stream().map(OrderItem::getLineAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    this.id = id;
    this.customerId = customerId;
    this.status = OrderStatus.PLACED;
    this.totalAmount = totalAmount;
    this.currency = requireCurrency(currency);
    this.items = new ArrayList<>(items);
    this.payments = new ArrayList<>();
    DomainEventPublisher.publish(
        new OrderPlaced(this.id, this.customerId, this.totalAmount, this.currency));
  }

  public void processPayment(Payment payment) {
    if (OrderStatus.PAID.equals(status)) {
      throw new OrderDomainException("Order is already paid.");
    }
    if (!currency.equals(payment.getCurrency())) {
      throw new OrderDomainException("Payment currency must match the order currency.");
    }
    if (payment.getAmount().compareTo(totalAmount) != 0) {
      throw new OrderDomainException("Payment amount must equal the order total amount.");
    }

    payments.add(payment);
    status = OrderStatus.PAID;
    DomainEventPublisher.publish(
        new PaymentProcessed(
            id, payment.getId(), payment.getAmount(), currency, payment.getTransactionId()));
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getCustomerId() {
    return customerId;
  }

  public void setCustomerId(Long customerId) {
    this.customerId = customerId;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public void setStatus(OrderStatus status) {
    this.status = status;
  }

  public BigDecimal getTotalAmount() {
    return totalAmount;
  }

  public void setTotalAmount(BigDecimal totalAmount) {
    this.totalAmount = totalAmount;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public List<OrderItem> getItems() {
    return List.copyOf(items);
  }

  public void setItems(List<OrderItem> items) {
    this.items = new ArrayList<>(items);
  }

  public List<Payment> getPayments() {
    return List.copyOf(payments);
  }

  public void setPayments(List<Payment> payments) {
    this.payments = new ArrayList<>(payments);
  }

  private static String requireCurrency(String currency) {
    if (currency == null || currency.isBlank()) {
      throw new OrderDomainException("Order currency is required.");
    }
    return currency;
  }
}
