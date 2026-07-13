package com.argenticommerce.platform.security;

public final class Permissions {

    private Permissions() {
    }

    public static final String TENANT_PRODUCT_READ = "TENANT:PRODUCT:READ";
    public static final String TENANT_PRODUCT_WRITE = "TENANT:PRODUCT:WRITE";
    public static final String TENANT_DESIGN_EDIT = "TENANT:DESIGN:EDIT";
    public static final String TENANT_PRICING_BULK = "TENANT:PRICING:BULK";
    public static final String TENANT_FEATURE_FLAGS = "TENANT:FEATURE_FLAGS:WRITE";
    public static final String TENANT_COLLABORATOR_MANAGE = "TENANT:COLLABORATOR:MANAGE";
    public static final String TENANT_INVENTORY_QR = "TENANT:INVENTORY:QR";
    public static final String TENANT_ARCA_INVOICE = "TENANT:ARCA:INVOICE";

    public static final String PLATFORM_TENANT_READ = "PLATFORM:TENANT:READ";
    public static final String PLATFORM_TENANT_WRITE = "PLATFORM:TENANT:WRITE";
    public static final String PLATFORM_COLLABORATOR_WRITE = "PLATFORM:COLLABORATOR:WRITE";
    public static final String PLATFORM_BREAK_GLASS = "PLATFORM:BREAK_GLASS:USE";
    public static final String PLATFORM_IMPERSONATE = "PLATFORM:IMPERSONATE";
    public static final String PLATFORM_SUBSCRIPTION_WRITE = "PLATFORM:SUBSCRIPTION:WRITE";
}
