package com.argenticommerce.platform.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LayoutUpdateRequest(
    @NotBlank String templateCode,
    @NotNull JsonNode layout
) {
}