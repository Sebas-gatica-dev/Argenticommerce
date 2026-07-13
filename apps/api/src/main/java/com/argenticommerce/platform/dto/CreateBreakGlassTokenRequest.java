package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateBreakGlassTokenRequest(
    @NotNull UUID targetUserId,
    @Min(5) int ttlMinutes
) {
}