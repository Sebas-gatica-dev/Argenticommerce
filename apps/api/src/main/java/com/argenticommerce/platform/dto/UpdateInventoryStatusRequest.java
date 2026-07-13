package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateInventoryStatusRequest(@NotBlank String status) {
}