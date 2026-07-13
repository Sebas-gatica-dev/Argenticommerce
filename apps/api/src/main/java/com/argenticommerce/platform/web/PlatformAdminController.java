package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.CreateCollaboratorRequest;
import com.argenticommerce.platform.dto.TenantResponse;
import com.argenticommerce.platform.dto.UpdateCollaboratorPermissionsRequest;
import com.argenticommerce.platform.dto.UserProfile;
import com.argenticommerce.platform.service.PlatformAdminService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform")
public class PlatformAdminController {

    private final PlatformAdminService platformAdminService;

    public PlatformAdminController(PlatformAdminService platformAdminService) {
        this.platformAdminService = platformAdminService;
    }

    @GetMapping("/tenants")
    @PreAuthorize("hasAuthority('PLATFORM:TENANT:READ')")
    public List<TenantResponse> listTenants() {
        return platformAdminService.listTenants();
    }

    @PostMapping("/collaborators")
    @PreAuthorize("hasAuthority('PLATFORM:COLLABORATOR:WRITE')")
    public UserProfile createCollaborator(@Valid @RequestBody CreateCollaboratorRequest request) {
        return platformAdminService.createCollaborator(request);
    }

    @PutMapping("/collaborators/{collaboratorId}/permissions")
    @PreAuthorize("hasAuthority('PLATFORM:COLLABORATOR:WRITE')")
    public UserProfile updateCollaboratorPermissions(
        @PathVariable UUID collaboratorId,
        @RequestBody UpdateCollaboratorPermissionsRequest request
    ) {
        return platformAdminService.updateCollaboratorPermissions(collaboratorId, request);
    }
}
