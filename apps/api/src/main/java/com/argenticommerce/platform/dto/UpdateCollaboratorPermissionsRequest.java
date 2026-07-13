package com.argenticommerce.platform.dto;

import java.util.Set;

public record UpdateCollaboratorPermissionsRequest(
    Set<String> permissions
) {
}
