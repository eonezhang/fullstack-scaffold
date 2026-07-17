package com.example.webapp.oms.ui.model;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    String sku,
    String itemName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal lineAmount) {}
