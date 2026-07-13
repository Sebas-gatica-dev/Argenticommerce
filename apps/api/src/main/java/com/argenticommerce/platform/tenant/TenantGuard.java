package com.argenticommerce.platform.tenant;

import com.argenticommerce.platform.exception.ForbiddenException;
import com.argenticommerce.platform.security.AppPrincipal;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TenantGuard {

    public UUID requireTenantId() {
        UUID tenantId = fromPrincipal();
        if (tenantId == null) {
            tenantId = TenantContext.getTenantId();
        }
        if (tenantId == null) {
            throw new ForbiddenException("Tenant context is required");
        }
        return tenantId;
    }

    public UUID currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppPrincipal principal) {
            return principal.userId();
        }
        throw new ForbiddenException("Authenticated user required");
    }

    public AppPrincipal requirePrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppPrincipal principal) {
            return principal;
        }
        throw new ForbiddenException("Authenticated user required");
    }

    public void assertTenant(UUID tenantId) {
        UUID current = requireTenantId();
        if (!current.equals(tenantId)) {
            throw new ForbiddenException("Cross-tenant access blocked");
        }
    }

    private UUID fromPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppPrincipal principal) {
            return principal.tenantId();
        }
        return null;
    }
}