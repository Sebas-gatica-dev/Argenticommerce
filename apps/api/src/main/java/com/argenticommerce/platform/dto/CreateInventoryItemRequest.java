package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateInventoryItemRequest(@NotBlank String sku) {
}