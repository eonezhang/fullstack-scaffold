package com.example.webapp.oms.domain.model;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.webapp.oms.domain.event.OrderPlaced;
import com.example.webapp.oms.domain.event.PaymentProcessed;
import com.example.webapp.oms.domain.exception.OrderDomainException;

import cn.tripcrm.common.events.DomainEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {
  private static final long ORDER_ID = 101L;
  private static final long CUSTOMER_ID = 202L;
  private static final long ITEM_ID = 303L;
  private static final long PAYMENT_ID = 404L;
  private static final String CURRENCY = "USD";
  private static final String TRANSACTION_ID = "txn-domain-1";

  @BeforeEach
  void clearEventsBeforeTest() {
    DomainEventPublisher.clear();
  }

  @AfterEach
  void clearEventsAfterTest() {
    DomainEventPublisher.clear();
  }

  @Test
  void placesOrderAndProcessesPayment() {
    Order order = newOrder();

    order.processPayment(
        Payment.process(
            PAYMENT_ID, new BigDecimal("39.98"), CURRENCY, PaymentMethod.CARD, TRANSACTION_ID));

    assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    assertThat(order.getPayments()).hasSize(1);
    assertThat(DomainEventPublisher.getAndClear())
        .extracting(Object::getClass)
        .containsExactly(OrderPlaced.class, PaymentProcessed.class);
  }

  @Test
  void rejectsPaymentAmountThatDoesNotMatchOrderTotal() {
    Order order = newOrder();

    Payment payment =
        Payment.process(
            PAYMENT_ID, new BigDecimal("10.00"), CURRENCY, PaymentMethod.CARD, TRANSACTION_ID);

    assertThatThrownBy(() -> order.processPayment(payment))
        .isInstanceOf(OrderDomainException.class)
        .hasMessageContaining("must equal");
  }

  private Order newOrder() {
    OrderItem item = OrderItem.create(ITEM_ID, "SKU-1", "Travel Bag", 2, new BigDecimal("19.99"));
    Order order = new Order();
    order.place(ORDER_ID, CUSTOMER_ID, CURRENCY, List.of(item));
    return order;
  }
}
