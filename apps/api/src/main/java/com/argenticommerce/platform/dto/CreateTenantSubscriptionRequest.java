package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record CreateTenantSubscriptionRequest(
    @NotBlank String planCode,
    @Email String payerEmail
) {
}
