package com.argenticommerce.platform.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ImpersonationRequest(@NotNull UUID targetUserId) {
}