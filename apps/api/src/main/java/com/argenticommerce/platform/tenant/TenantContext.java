package com.argenticommerce.platform.tenant;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<UUID> TENANT = new ThreadLocal<>();
    private static final ThreadLocal<String> TENANT_SLUG = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID tenantId, String tenantSlug) {
        TENANT.set(tenantId);
        TENANT_SLUG.set(tenantSlug);
    }

    public static UUID getTenantId() {
        return TENANT.get();
    }

    public static String getTenantSlug() {
        return TENANT_SLUG.get();
    }

    public static void clear() {
        TENANT.remove();
        TENANT_SLUG.remove();
    }
}