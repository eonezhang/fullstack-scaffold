package com.example.webapp.oms.application.dto;

import java.math.BigDecimal;

public record OrderItemView(
    Long id,
    String sku,
    String itemName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal lineAmount) {}
