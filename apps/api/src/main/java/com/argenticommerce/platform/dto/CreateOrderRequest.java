package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
    @Email @NotBlank String buyerEmail,
    @NotEmpty List<OrderItemRequest> items,
    @NotBlank String successUrl,
    @NotBlank String failureUrl,
    @NotBlank String pendingUrl
) {

    public record OrderItemRequest(UUID productId, int quantity) {
    }
}