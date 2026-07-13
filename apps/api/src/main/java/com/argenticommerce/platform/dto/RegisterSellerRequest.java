package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterSellerRequest(
    @NotBlank String tenantName,
    @NotBlank String tenantSlug,
    @Email @NotBlank String ownerEmail,
    @NotBlank String ownerPassword,
    @NotBlank String ownerDisplayName
) {
}