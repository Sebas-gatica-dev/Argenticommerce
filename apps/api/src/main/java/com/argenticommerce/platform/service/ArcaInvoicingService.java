package com.argenticommerce.platform.service;

import com.argenticommerce.platform.dto.ArcaInvoicePreviewRequest;
import com.argenticommerce.platform.dto.ArcaInvoiceResponse;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.modules.arcainvoicing.ArcaInvoicingProvider;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class ArcaInvoicingService {

    public static final String FLAG_KEY = "arca.invoicing";

    private final ArcaInvoicingProvider provider;
    private final FeatureFlagService featureFlagService;
    private final TenantGuard tenantGuard;
    private final SubscriptionService subscriptionService;

    public ArcaInvoicingService(
        ArcaInvoicingProvider provider,
        FeatureFlagService featureFlagService,
        TenantGuard tenantGuard,
        SubscriptionService subscriptionService
    ) {
        this.provider = provider;
        this.featureFlagService = featureFlagService;
        this.tenantGuard = tenantGuard;
        this.subscriptionService = subscriptionService;
    }

    @PreAuthorize("hasAuthority('TENANT:ARCA:INVOICE')")
    public ArcaInvoiceResponse issueMockInvoice(ArcaInvoicePreviewRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        if (!subscriptionService.hasPanelAccess(tenantId)) {
            throw new BadRequestException("Tenant subscription is not active");
        }
        if (!featureFlagService.isEnabled(tenantId, FLAG_KEY)) {
            throw new BadRequestException("Feature arca.invoicing is disabled for this tenant");
        }
        return provider.issueInvoice(tenantId, request);
    }
}
