package com.argenticommerce.platform.dto;

public record AuthResponse(
    String accessToken,
    long expiresAtEpochSeconds,
    UserProfile profile
) {
}