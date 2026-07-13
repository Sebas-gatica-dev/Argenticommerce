package com.argenticommerce.platform.security;

import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.domain.UserPermissionOverride;
import com.argenticommerce.platform.repository.UserPermissionOverrideRepository;
import com.argenticommerce.platform.domain.UserScope;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AppPrincipalFactory {

    private final UserPermissionOverrideRepository userPermissionOverrideRepository;

    public AppPrincipalFactory(UserPermissionOverrideRepository userPermissionOverrideRepository) {
        this.userPermissionOverrideRepository = userPermissionOverrideRepository;
    }

    public AppPrincipal fromUser(UserAccount user, UUID actingUserId, boolean breakGlass) {
        Set<String> roleCodes = new HashSet<>(user.getRoles().stream().map(role -> role.getCode()).toList());
        Set<String> authorities = new HashSet<>(user.getRoles().stream()
            .flatMap(role -> role.getPermissions().stream().map(permission -> permission.getCode()))
            .collect(java.util.stream.Collectors.toSet()));

        for (UserPermissionOverride override : userPermissionOverrideRepository.findByUserId(user.getId())) {
            if (override.isGranted()) {
                authorities.add(override.getPermissionCode());
            } else {
                authorities.remove(override.getPermissionCode());
            }
        }

        authorities.addAll(roleCodes);

        return new AppPrincipal(
            user.getId(),
            user.getEmail(),
            user.getDisplayName(),
            UserScope.valueOf(user.getScope()),
            user.getTenantId(),
            roleCodes,
            authorities,
            actingUserId,
            breakGlass
        );
    }
}
