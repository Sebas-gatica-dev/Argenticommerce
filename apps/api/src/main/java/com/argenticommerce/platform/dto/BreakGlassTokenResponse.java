package com.argenticommerce.platform.dto;

import java.time.OffsetDateTime;

public record BreakGlassTokenResponse(
    String token,
    OffsetDateTime expiresAt
) {
}