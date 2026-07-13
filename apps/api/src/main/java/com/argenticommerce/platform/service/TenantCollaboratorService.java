package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.domain.UserScope;
import com.argenticommerce.platform.dto.CreateTenantCollaboratorRequest;
import com.argenticommerce.platform.dto.PermissionOptionResponse;
import com.argenticommerce.platform.dto.TenantCollaboratorResponse;
import com.argenticommerce.platform.dto.UpdateCollaboratorPermissionsRequest;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantCollaboratorService {

    private static final Set<String> ASSIGNABLE_TENANT_PERMISSIONS = Set.of(
        Permissions.TENANT_PRODUCT_READ,
        Permissions.TENANT_PRODUCT_WRITE,
        Permissions.TENANT_DESIGN_EDIT,
        Permissions.TENANT_PRICING_BULK,
        Permissions.TENANT_FEATURE_FLAGS,
        Permissions.TENANT_COLLABORATOR_MANAGE,
        Permissions.TENANT_INVENTORY_QR,
        Permissions.TENANT_ARCA_INVOICE
    );

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantGuard tenantGuard;
    private final PermissionOverrideService permissionOverrideService;
    private final AppPrincipalFactory principalFactory;

    public TenantCollaboratorService(
        UserAccountRepository userAccountRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        TenantGuard tenantGuard,
        PermissionOverrideService permissionOverrideService,
        AppPrincipalFactory principalFactory
    ) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tenantGuard = tenantGuard;
        this.permissionOverrideService = permissionOverrideService;
        this.principalFactory = principalFactory;
    }

    @PreAuthorize("hasAuthority('TENANT:COLLABORATOR:MANAGE')")
    public List<TenantCollaboratorResponse> listCollaborators() {
        UUID tenantId = tenantGuard.requireTenantId();
        return userAccountRepository.findByTenantIdAndScope(tenantId, UserScope.TENANT.name()).stream()
            .filter(user -> user.getRoles().stream().anyMatch(role -> Roles.TENANT_COLLABORATOR.equals(role.getCode())))
            .map(this::toResponse)
            .toList();
    }

    @PreAuthorize("hasAuthority('TENANT:COLLABORATOR:MANAGE')")
    public List<PermissionOptionResponse> listAssignablePermissions() {
        return List.of(
            new PermissionOptionResponse(Permissions.TENANT_PRODUCT_READ, "Ver catalogo y productos"),
            new PermissionOptionResponse(Permissions.TENANT_PRODUCT_WRITE, "Crear y editar productos"),
            new PermissionOptionResponse(Permissions.TENANT_DESIGN_EDIT, "Editar diseno y secciones"),
            new PermissionOptionResponse(Permissions.TENANT_PRICING_BULK, "Aplicar ajustes masivos de precios"),
            new PermissionOptionResponse(Permissions.TENANT_FEATURE_FLAGS, "Activar o desactivar feature flags"),
            new PermissionOptionResponse(Permissions.TENANT_COLLABORATOR_MANAGE, "Gestionar permisos de otros colaboradores"),
            new PermissionOptionResponse(Permissions.TENANT_INVENTORY_QR, "Acceder al modulo de inventario QR"),
            new PermissionOptionResponse(Permissions.TENANT_ARCA_INVOICE, "Emitir comprobantes ARCA")
        );
    }

    @PreAuthorize("hasAuthority('TENANT:COLLABORATOR:MANAGE')")
    @Transactional
    public TenantCollaboratorResponse createCollaborator(CreateTenantCollaboratorRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();

        userAccountRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new BadRequestException("Email already exists");
        });

        var collaboratorRole = roleRepository.findByCodeIn(List.of(Roles.TENANT_COLLABORATOR)).stream().findFirst()
            .orElseThrow(() -> new BadRequestException("Tenant collaborator role missing"));

        UserAccount user = new UserAccount();
        user.setEmail(request.email().toLowerCase(Locale.ROOT));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName());
        user.setScope(UserScope.TENANT.name());
        user.setTenantId(tenantId);
        user.setRoles(Set.of(collaboratorRole));
        user.setEnabled(true);
        user = userAccountRepository.save(user);

        Set<String> desiredPermissions = permissionOverrideService.normalizeRequestedPermissions(
            request.permissions(),
            ASSIGNABLE_TENANT_PERMISSIONS,
            Set.of(Permissions.TENANT_PRODUCT_READ)
        );
        permissionOverrideService.applyPermissionSet(user, desiredPermissions, ASSIGNABLE_TENANT_PERMISSIONS);

        UserAccount persisted = userAccountRepository.findById(user.getId())
            .orElseThrow(() -> new NotFoundException("Collaborator not found"));
        return toResponse(persisted);
    }

    @PreAuthorize("hasAuthority('TENANT:COLLABORATOR:MANAGE')")
    @Transactional
    public TenantCollaboratorResponse updatePermissions(UUID collaboratorId, UpdateCollaboratorPermissionsRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        if (tenantGuard.currentUserId().equals(collaboratorId)) {
            throw new BadRequestException("Cannot update your own collaborator permissions");
        }

        UserAccount user = userAccountRepository.findById(collaboratorId)
            .orElseThrow(() -> new NotFoundException("Collaborator not found"));
        if (!UserScope.TENANT.name().equals(user.getScope()) || !tenantId.equals(user.getTenantId())) {
            throw new BadRequestException("Collaborator does not belong to this tenant");
        }
        if (user.getRoles().stream().noneMatch(role -> Roles.TENANT_COLLABORATOR.equals(role.getCode()))) {
            throw new BadRequestException("Target user is not a tenant collaborator");
        }

        Set<String> desiredPermissions = permissionOverrideService.normalizeRequestedPermissions(
            request.permissions(),
            ASSIGNABLE_TENANT_PERMISSIONS,
            Set.of(Permissions.TENANT_PRODUCT_READ)
        );
        permissionOverrideService.applyPermissionSet(user, desiredPermissions, ASSIGNABLE_TENANT_PERMISSIONS);

        UserAccount persisted = userAccountRepository.findById(collaboratorId)
            .orElseThrow(() -> new NotFoundException("Collaborator not found"));
        return toResponse(persisted);
    }

    private TenantCollaboratorResponse toResponse(UserAccount user) {
        var principal = principalFactory.fromUser(user, null, false);
        return new TenantCollaboratorResponse(
            user.getId(),
            user.getEmail(),
            user.getDisplayName(),
            user.isEnabled(),
            principal.roles(),
            principal.authorities()
        );
    }
}
