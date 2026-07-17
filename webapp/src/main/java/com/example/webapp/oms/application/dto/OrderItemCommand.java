package com.example.webapp.oms.application.dto;

import java.math.BigDecimal;

public record OrderItemCommand(
    String sku, String itemName, Integer quantity, BigDecimal unitPrice) {}
