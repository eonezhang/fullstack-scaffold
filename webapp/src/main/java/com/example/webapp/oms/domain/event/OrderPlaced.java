package com.example.webapp.oms.domain.event;

import java.math.BigDecimal;

public record OrderPlaced(Long orderId, Long customerId, BigDecimal totalAmount, String currency) {}
