package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotNull;

public record BulkVisibilityRequest(
    @NotNull Boolean visible,
    String category,
    String tag
) {
}