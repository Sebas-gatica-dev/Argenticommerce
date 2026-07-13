package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.domain.UserPermissionOverride;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.repository.PermissionRepository;
import com.argenticommerce.platform.repository.UserPermissionOverrideRepository;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PermissionOverrideService {

    private final UserPermissionOverrideRepository userPermissionOverrideRepository;
    private final PermissionRepository permissionRepository;

    public PermissionOverrideService(
        UserPermissionOverrideRepository userPermissionOverrideRepository,
        PermissionRepository permissionRepository
    ) {
        this.userPermissionOverrideRepository = userPermissionOverrideRepository;
        this.permissionRepository = permissionRepository;
    }

    public Set<String> normalizeRequestedPermissions(Set<String> rawPermissions, Set<String> allowedPermissions, Set<String> mandatoryPermissions) {
        Set<String> normalized = new HashSet<>();
        if (rawPermissions != null) {
            normalized = rawPermissions.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(java.util.stream.Collectors.toSet());
        }

        normalized.addAll(mandatoryPermissions);

        if (!allowedPermissions.containsAll(normalized)) {
            Set<String> unsupported = new HashSet<>(normalized);
            unsupported.removeAll(allowedPermissions);
            throw new BadRequestException("Unsupported permissions: " + String.join(", ", unsupported));
        }

        int knownPermissions = permissionRepository.findByCodeIn(allowedPermissions).size();
        if (knownPermissions != allowedPermissions.size()) {
            throw new BadRequestException("Permission catalog is not seeded correctly");
        }

        return normalized;
    }

    public void applyPermissionSet(UserAccount user, Set<String> desiredPermissions, Set<String> allowedPermissions) {
        Set<String> rolePermissions = user.getRoles().stream()
            .flatMap(role -> role.getPermissions().stream().map(permission -> permission.getCode()))
            .collect(java.util.stream.Collectors.toSet());
        applyPermissionSet(user.getId(), rolePermissions, desiredPermissions, allowedPermissions);
    }

    public void applyPermissionSet(
        UUID userId,
        Set<String> rolePermissions,
        Set<String> desiredPermissions,
        Set<String> allowedPermissions
    ) {
        for (String permissionCode : allowedPermissions) {
            boolean shouldHavePermission = desiredPermissions.contains(permissionCode);
            boolean grantedByRole = rolePermissions.contains(permissionCode);
            UserPermissionOverride existing = userPermissionOverrideRepository.findByUserIdAndPermissionCode(userId, permissionCode).orElse(null);

            if (shouldHavePermission == grantedByRole) {
                if (existing != null) {
                    userPermissionOverrideRepository.delete(existing);
                }
                continue;
            }

            UserPermissionOverride override = existing == null ? new UserPermissionOverride() : existing;
            override.setUserId(userId);
            override.setPermissionCode(permissionCode);
            override.setGranted(shouldHavePermission);
            userPermissionOverrideRepository.save(override);
        }
    }
}
