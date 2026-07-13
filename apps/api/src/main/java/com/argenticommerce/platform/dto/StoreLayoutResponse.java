package com.argenticommerce.platform.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record StoreLayoutResponse(
    String tenantSlug,
    String pageSlug,
    String templateCode,
    JsonNode layout
) {
}