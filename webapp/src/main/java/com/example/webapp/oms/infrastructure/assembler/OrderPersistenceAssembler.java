package com.example.webapp.oms.infrastructure.assembler;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.model.OrderItem;
import com.example.webapp.oms.domain.model.Payment;
import com.example.webapp.oms.infrastructure.mapper.OrderPersistenceMapper;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderItemPO;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderPO;
import com.example.webapp.oms.infrastructure.persistence.entity.PaymentPO;

@Component
public class OrderPersistenceAssembler {
  private final OrderPersistenceMapper mapper;

  /**
   * Creates a persistence assembler.
   *
   * @param mapper MapStruct mapper used by this assembler
   */
  public OrderPersistenceAssembler(OrderPersistenceMapper mapper) {
    this.mapper = mapper;
  }

  /**
   * Converts a domain order into a persistence object.
   *
   * @param order domain order
   * @return order persistence object
   */
  public OrderPO toOrderPO(Order order) {
    return mapper.toOrderPO(order);
  }

  /**
   * Copies domain order state into an existing persistence object.
   *
   * @param order domain order
   * @param orderPO target persistence object
   * @return updated persistence object
   */
  public OrderPO updateOrderPO(Order order, OrderPO orderPO) {
    mapper.updateOrderPO(order, orderPO);
    return orderPO;
  }

  /**
   * Converts a domain order item into a persistence object.
   *
   * @param orderId owning order identifier
   * @param item domain order item
   * @return item persistence object
   */
  public OrderItemPO toOrderItemPO(Long orderId, OrderItem item) {
    OrderItemPO itemPO = mapper.toOrderItemPO(item);
    itemPO.setOrderId(orderId);
    return itemPO;
  }

  /**
   * Converts a domain payment into a persistence object.
   *
   * @param orderId owning order identifier
   * @param payment domain payment
   * @return payment persistence object
   */
  public PaymentPO toPaymentPO(Long orderId, Payment payment) {
    PaymentPO paymentPO = mapper.toPaymentPO(payment);
    paymentPO.setOrderId(orderId);
    return paymentPO;
  }

  /**
   * Converts persistence objects into a domain order.
   *
   * @param orderPO order persistence object
   * @param items item persistence objects
   * @param payments payment persistence objects
   * @return domain order
   */
  public Order toOrder(OrderPO orderPO, List<OrderItemPO> items, List<PaymentPO> payments) {
    return mapper.toOrder(orderPO, items, payments);
  }
}
