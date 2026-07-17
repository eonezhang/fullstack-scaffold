package com.example.webapp.oms.infrastructure.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.model.OrderItem;
import com.example.webapp.oms.domain.model.Payment;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderItemPO;
import com.example.webapp.oms.infrastructure.persistence.entity.OrderPO;
import com.example.webapp.oms.infrastructure.persistence.entity.PaymentPO;

@Mapper(componentModel = "spring")
public interface OrderPersistenceMapper {
  /**
   * Converts a domain order into a persistence object.
   *
   * @param order domain order
   * @return order persistence object
   */
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  OrderPO toOrderPO(Order order);

  /**
   * Copies domain order state into an existing persistence object.
   *
   * @param order domain order
   * @param orderPO target persistence object
   */
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  void updateOrderPO(Order order, @MappingTarget OrderPO orderPO);

  /**
   * Converts a domain item into a persistence object.
   *
   * @param item domain order item
   * @return item persistence object
   */
  @Mapping(target = "orderId", ignore = true)
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  OrderItemPO toOrderItemPO(OrderItem item);

  /**
   * Converts a domain payment into a persistence object.
   *
   * @param payment domain payment
   * @return payment persistence object
   */
  @Mapping(target = "orderId", ignore = true)
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  PaymentPO toPaymentPO(Payment payment);

  /**
   * Converts persistence objects into a domain order.
   *
   * @param orderPO order persistence object
   * @param items item persistence objects
   * @param payments payment persistence objects
   * @return domain order
   */
  @Mapping(target = "id", source = "orderPO.id")
  @Mapping(target = "customerId", source = "orderPO.customerId")
  @Mapping(target = "status", source = "orderPO.status")
  @Mapping(target = "totalAmount", source = "orderPO.totalAmount")
  @Mapping(target = "currency", source = "orderPO.currency")
  @Mapping(target = "items", source = "items")
  @Mapping(target = "payments", source = "payments")
  Order toOrder(OrderPO orderPO, List<OrderItemPO> items, List<PaymentPO> payments);

  /**
   * Converts an item persistence object into a domain item.
   *
   * @param itemPO item persistence object
   * @return domain order item
   */
  OrderItem toOrderItem(OrderItemPO itemPO);

  /**
   * Converts a payment persistence object into a domain payment.
   *
   * @param paymentPO payment persistence object
   * @return domain payment
   */
  Payment toPayment(PaymentPO paymentPO);
}
