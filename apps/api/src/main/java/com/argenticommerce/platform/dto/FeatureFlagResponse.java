package com.argenticommerce.platform.dto;

public record FeatureFlagResponse(
    String key,
    boolean enabled
) {
}