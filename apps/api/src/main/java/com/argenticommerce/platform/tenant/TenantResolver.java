package com.argenticommerce.platform.tenant;

import com.argenticommerce.platform.repository.TenantRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class TenantResolver {

    private static final Pattern PUBLIC_TENANT_PATH = Pattern.compile("/api/public/t/([^/]+)");

    private final TenantRepository tenantRepository;

    public TenantResolver(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Optional<ResolvedTenant> resolveFromRequest(HttpServletRequest request) {
        String slug = request.getHeader("X-Tenant-Slug");
        if (slug == null || slug.isBlank()) {
            slug = slugFromPath(request.getRequestURI()).orElseGet(() -> slugFromHost(request.getServerName()).orElse(null));
        }

        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }

        return tenantRepository.findBySlugAndActiveTrue(slug).map(t -> new ResolvedTenant(t.getId(), t.getSlug()));
    }

    public UUID resolveIdBySlug(String slug) {
        return tenantRepository.findBySlugAndActiveTrue(slug)
            .map(t -> t.getId())
            .orElseThrow(() -> new IllegalArgumentException("Tenant not found for slug " + slug));
    }

    private Optional<String> slugFromPath(String path) {
        Matcher matcher = PUBLIC_TENANT_PATH.matcher(path);
        if (matcher.find()) {
            return Optional.ofNullable(matcher.group(1));
        }
        return Optional.empty();
    }

    private Optional<String> slugFromHost(String host) {
        if (host == null || host.isBlank() || host.startsWith("localhost")) {
            return Optional.empty();
        }
        String[] chunks = host.split("\\.");
        if (chunks.length < 2) {
            return Optional.empty();
        }
        return Optional.of(chunks[0]);
    }

    public record ResolvedTenant(UUID tenantId, String tenantSlug) {
    }
}