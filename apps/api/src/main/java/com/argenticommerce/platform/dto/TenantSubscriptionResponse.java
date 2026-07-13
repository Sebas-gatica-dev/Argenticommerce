package com.argenticommerce.platform.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TenantSubscriptionResponse(
    UUID tenantId,
    String planCode,
    String status,
    OffsetDateTime currentPeriodEnd
) {
}