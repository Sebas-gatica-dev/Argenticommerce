package com.argenticommerce.platform.tenant;

import com.argenticommerce.platform.security.AppPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TenantContextFilter extends OncePerRequestFilter {

    private final TenantResolver tenantResolver;

    public TenantContextFilter(TenantResolver tenantResolver) {
        this.tenantResolver = tenantResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        Optional<TenantResolver.ResolvedTenant> resolved = tenantResolver.resolveFromRequest(request);
        UUID authTenantId = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppPrincipal principal) {
            authTenantId = principal.tenantId();
        }

        try {
            UUID finalTenantId = authTenantId;
            String finalSlug = null;
            if (resolved.isPresent()) {
                finalSlug = resolved.get().tenantSlug();
                if (authTenantId != null && !authTenantId.equals(resolved.get().tenantId())) {
                    throw new AccessDeniedException("Tenant mismatch");
                }
                finalTenantId = resolved.get().tenantId();
            }

            if (finalTenantId != null) {
                TenantContext.set(finalTenantId, finalSlug);
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}