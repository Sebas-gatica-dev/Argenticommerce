package com.argenticommerce.platform.dto;

import java.util.UUID;

public record InventoryItemResponse(
    UUID id,
    String sku,
    String qrCode,
    String status
) {
}