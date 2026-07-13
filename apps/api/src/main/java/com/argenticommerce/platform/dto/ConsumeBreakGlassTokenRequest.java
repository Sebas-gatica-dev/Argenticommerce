package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record ConsumeBreakGlassTokenRequest(@NotBlank String token) {
}