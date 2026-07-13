package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ArcaInvoicePreviewRequest(
    @NotNull UUID orderId,
    @NotBlank String documentType,
    @NotBlank String documentNumber
) {
}