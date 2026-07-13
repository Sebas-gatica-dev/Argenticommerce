package com.argenticommerce.platform.dto;

import java.util.Set;
import java.util.UUID;

public record UserProfile(
    UUID id,
    String email,
    String displayName,
    String scope,
    UUID tenantId,
    Set<String> roles,
    Set<String> authorities
) {
}
