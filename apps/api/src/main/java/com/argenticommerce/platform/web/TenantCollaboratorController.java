package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.CreateTenantCollaboratorRequest;
import com.argenticommerce.platform.dto.PermissionOptionResponse;
import com.argenticommerce.platform.dto.TenantCollaboratorResponse;
import com.argenticommerce.platform.dto.UpdateCollaboratorPermissionsRequest;
import com.argenticommerce.platform.service.TenantCollaboratorService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/collaborators")
public class TenantCollaboratorController {

    private final TenantCollaboratorService tenantCollaboratorService;

    public TenantCollaboratorController(TenantCollaboratorService tenantCollaboratorService) {
        this.tenantCollaboratorService = tenantCollaboratorService;
    }

    @GetMapping
    public List<TenantCollaboratorResponse> list() {
        return tenantCollaboratorService.listCollaborators();
    }

    @GetMapping("/permissions")
    public List<PermissionOptionResponse> permissions() {
        return tenantCollaboratorService.listAssignablePermissions();
    }

    @PostMapping
    public TenantCollaboratorResponse create(@Valid @RequestBody CreateTenantCollaboratorRequest request) {
        return tenantCollaboratorService.createCollaborator(request);
    }

    @PutMapping("/{collaboratorId}/permissions")
    public TenantCollaboratorResponse updatePermissions(
        @PathVariable UUID collaboratorId,
        @RequestBody UpdateCollaboratorPermissionsRequest request
    ) {
        return tenantCollaboratorService.updatePermissions(collaboratorId, request);
    }
}
