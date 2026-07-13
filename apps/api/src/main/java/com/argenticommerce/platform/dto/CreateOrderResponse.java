package com.argenticommerce.platform.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderResponse(
    UUID orderId,
    String externalReference,
    BigDecimal totalAmount,
    String initPoint,
    String status
) {
}