package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record FeatureFlagUpdateRequest(
    @NotBlank String key,
    boolean enabled
) {
}