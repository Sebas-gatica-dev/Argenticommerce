package com.argenticommerce.platform.dto;

public record ArcaInvoiceResponse(
    String status,
    String cae,
    boolean mock,
    String notes
) {
}