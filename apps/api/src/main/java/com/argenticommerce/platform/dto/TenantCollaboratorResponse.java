package com.argenticommerce.platform.dto;

import java.util.Set;
import java.util.UUID;

public record TenantCollaboratorResponse(
    UUID id,
    String email,
    String displayName,
    boolean enabled,
    Set<String> roles,
    Set<String> authorities
) {
}
