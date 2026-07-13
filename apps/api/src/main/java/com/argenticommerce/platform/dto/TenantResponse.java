package com.argenticommerce.platform.dto;

import java.util.UUID;

public record TenantResponse(
    UUID id,
    String slug,
    String name,
    String selectedTemplate,
    String subscriptionStatus,
    boolean active
) {
}