package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record BulkPriceAdjustmentRequest(
    @NotNull @DecimalMin("-99.00") @DecimalMax("500.00") BigDecimal percentage,
    String category,
    String tag
) {
}