package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreatePlanRequest(
    @NotBlank String code,
    @NotBlank String name,
    @NotNull @DecimalMin("0.0") BigDecimal amount,
    @NotBlank String intervalType
) {
}