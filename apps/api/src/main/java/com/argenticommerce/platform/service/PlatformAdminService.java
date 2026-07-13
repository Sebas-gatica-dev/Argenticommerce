package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.domain.UserScope;
import com.argenticommerce.platform.dto.CreateCollaboratorRequest;
import com.argenticommerce.platform.dto.TenantResponse;
import com.argenticommerce.platform.dto.UpdateCollaboratorPermissionsRequest;
import com.argenticommerce.platform.dto.UserProfile;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.RoleRepository;
import com.argenticommerce.platform.repository.UserAccountRepository;
import com.argenticommerce.platform.security.AppPrincipalFactory;
import com.argenticommerce.platform.security.Permissions;
import com.argenticommerce.platform.security.Roles;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformAdminService {

    private static final Set<String> ASSIGNABLE_PLATFORM_PERMISSIONS = Set.of(
        Permissions.PLATFORM_TENANT_READ,
        Permissions.PLATFORM_TENANT_WRITE,
        Permissions.PLATFORM_COLLABORATOR_WRITE,
        Permissions.PLATFORM_BREAK_GLASS,
        Permissions.PLATFORM_IMPERSONATE,
        Permissions.PLATFORM_SUBSCRIPTION_WRITE
    );

    private final TenantService tenantService;
    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionOverrideService permissionOverrideService;
    private final AppPrincipalFactory principalFactory;
    private final TenantGuard tenantGuard;

    public PlatformAdminService(
        TenantService tenantService,
        UserAccountRepository userAccountRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        PermissionOverrideService permissionOverrideService,
        AppPrincipalFactory principalFactory,
        TenantGuard tenantGuard
    ) {
        this.tenantService = tenantService;
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.permissionOverrideService = permissionOverrideService;
        this.principalFactory = principalFactory;
        this.tenantGuard = tenantGuard;
    }

    public List<TenantResponse> listTenants() {
        return tenantService.listTenants();
    }

    @Transactional
    public UserProfile createCollaborator(CreateCollaboratorRequest request) {
        userAccountRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new BadRequestException("Email already exists");
        });

        var collaboratorRole = roleRepository.findByCodeIn(List.of(Roles.PLATFORM_COLLABORATOR)).stream().findFirst()
            .orElseThrow(() -> new BadRequestException("Platform collaborator role missing"));

        UserAccount user = new UserAccount();
        user.setEmail(request.email().toLowerCase(Locale.ROOT));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName());
        user.setScope(UserScope.PLATFORM.name());
        user.setTenantId(null);
        user.setRoles(Set.of(collaboratorRole));
        user.setEnabled(true);
        user = userAccountRepository.save(user);

        Set<String> desiredPermissions = permissionOverrideService.normalizeRequestedPermissions(
            request.permissions(),
            ASSIGNABLE_PLATFORM_PERMISSIONS,
            Set.of(Permissions.PLATFORM_TENANT_READ, Permissions.PLATFORM_SUBSCRIPTION_WRITE)
        );
        permissionOverrideService.applyPermissionSet(user, desiredPermissions, ASSIGNABLE_PLATFORM_PERMISSIONS);

        return toProfile(userAccountRepository.findById(user.getId()).orElseThrow(() -> new NotFoundException("Collaborator not found")));
    }

    @Transactional
    public UserProfile updateCollaboratorPermissions(UUID collaboratorId, UpdateCollaboratorPermissionsRequest request) {
        if (tenantGuard.currentUserId().equals(collaboratorId)) {
            throw new BadRequestException("Cannot update your own collaborator permissions");
        }

        UserAccount user = userAccountRepository.findById(collaboratorId)
            .orElseThrow(() -> new NotFoundException("Collaborator not found"));

        if (!UserScope.PLATFORM.name().equals(user.getScope())) {
            throw new BadRequestException("Only platform collaborators are supported");
        }
        boolean isPlatformCollaborator = user.getRoles().stream().anyMatch(role -> Roles.PLATFORM_COLLABORATOR.equals(role.getCode()));
        if (!isPlatformCollaborator) {
            throw new BadRequestException("Target user is not a platform collaborator");
        }

        Set<String> desiredPermissions = permissionOverrideService.normalizeRequestedPermissions(
            request.permissions(),
            ASSIGNABLE_PLATFORM_PERMISSIONS,
            Set.of(Permissions.PLATFORM_TENANT_READ, Permissions.PLATFORM_SUBSCRIPTION_WRITE)
        );
        permissionOverrideService.applyPermissionSet(user, desiredPermissions, ASSIGNABLE_PLATFORM_PERMISSIONS);

        return toProfile(userAccountRepository.findById(collaboratorId).orElseThrow(() -> new NotFoundException("Collaborator not found")));
    }

    private UserProfile toProfile(UserAccount user) {
        var principal = principalFactory.fromUser(user, null, false);
        return new UserProfile(
            principal.userId(),
            principal.email(),
            principal.displayName(),
            principal.scope().name(),
            principal.tenantId(),
            principal.roles(),
            principal.authorities()
        );
    }
}
