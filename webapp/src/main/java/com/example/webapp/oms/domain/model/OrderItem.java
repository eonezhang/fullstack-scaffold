package com.example.webapp.oms.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.example.webapp.oms.domain.exception.OrderDomainException;

public class OrderItem {
  private Long id;
  private String sku;
  private String itemName;
  private Integer quantity;
  private BigDecimal unitPrice;
  private BigDecimal lineAmount;

  public OrderItem() {}

  public OrderItem(
      Long id,
      String sku,
      String itemName,
      Integer quantity,
      BigDecimal unitPrice,
      BigDecimal lineAmount) {
    this.id = id;
    this.sku = sku;
    this.itemName = itemName;
    this.quantity = quantity;
    this.unitPrice = unitPrice;
    this.lineAmount = lineAmount;
  }

  public static OrderItem create(
      Long id, String sku, String itemName, Integer quantity, BigDecimal unitPrice) {
    if (quantity == null || quantity <= 0) {
      throw new OrderDomainException("Order item quantity must be greater than zero.");
    }
    if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
      throw new OrderDomainException("Order item unit price must be greater than zero.");
    }

    BigDecimal lineAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
    return new OrderItem(
        id,
        requireText(sku, "Order item SKU is required."),
        requireText(itemName, "Order item name is required."),
        quantity,
        unitPrice,
        lineAmount);
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getSku() {
    return sku;
  }

  public void setSku(String sku) {
    this.sku = sku;
  }

  public String getItemName() {
    return itemName;
  }

  public void setItemName(String itemName) {
    this.itemName = itemName;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public void setUnitPrice(BigDecimal unitPrice) {
    this.unitPrice = unitPrice;
  }

  public BigDecimal getLineAmount() {
    return lineAmount;
  }

  public void setLineAmount(BigDecimal lineAmount) {
    this.lineAmount = lineAmount;
  }

  private static String requireText(String value, String message) {
    if (Objects.requireNonNullElse(value, "").isBlank()) {
      throw new OrderDomainException(message);
    }
    return value;
  }
}
