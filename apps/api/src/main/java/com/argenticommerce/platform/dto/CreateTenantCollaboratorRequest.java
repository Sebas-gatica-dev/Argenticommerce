package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record CreateTenantCollaboratorRequest(
    @Email @NotBlank String email,
    @NotBlank String password,
    @NotBlank String displayName,
    Set<String> permissions
) {
}
