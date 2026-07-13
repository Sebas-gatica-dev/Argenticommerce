package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.SubscriptionPlan;
import com.argenticommerce.platform.domain.Tenant;
import com.argenticommerce.platform.domain.TenantSubscription;
import com.argenticommerce.platform.dto.CreatePlanRequest;
import com.argenticommerce.platform.dto.CreateTenantSubscriptionRequest;
import com.argenticommerce.platform.dto.TenantSubscriptionResponse;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.SubscriptionPlanRepository;
import com.argenticommerce.platform.repository.TenantSubscriptionRepository;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionService {

    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final TenantSubscriptionRepository tenantSubscriptionRepository;
    private final MercadoPagoClient mercadoPagoClient;
    private final TenantService tenantService;
    private final TenantGuard tenantGuard;

    public SubscriptionService(
        SubscriptionPlanRepository subscriptionPlanRepository,
        TenantSubscriptionRepository tenantSubscriptionRepository,
        MercadoPagoClient mercadoPagoClient,
        TenantService tenantService,
        TenantGuard tenantGuard
    ) {
        this.subscriptionPlanRepository = subscriptionPlanRepository;
        this.tenantSubscriptionRepository = tenantSubscriptionRepository;
        this.mercadoPagoClient = mercadoPagoClient;
        this.tenantService = tenantService;
        this.tenantGuard = tenantGuard;
    }

    @PreAuthorize("hasAuthority('PLATFORM:SUBSCRIPTION:WRITE')")
    @Transactional
    public SubscriptionPlan createPlan(CreatePlanRequest request) {
        SubscriptionPlan plan = subscriptionPlanRepository.findByCode(request.code()).orElseGet(SubscriptionPlan::new);
        plan.setCode(request.code());
        plan.setName(request.name());
        plan.setAmount(request.amount());
        plan.setIntervalType(request.intervalType());
        plan = subscriptionPlanRepository.save(plan);

        MercadoPagoClient.CreatedPlan mpPlan = mercadoPagoClient.createPlan(plan);
        plan.setMercadoPagoPlanId(mpPlan.planId());
        return subscriptionPlanRepository.save(plan);
    }

    @PreAuthorize("hasAuthority('TENANT:FEATURE_FLAGS:WRITE') or hasAuthority('TENANT:PRODUCT:WRITE')")
    @Transactional
    public TenantSubscriptionResponse subscribeCurrentTenant(CreateTenantSubscriptionRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        Tenant tenant = tenantService.getById(tenantId);
        SubscriptionPlan plan = subscriptionPlanRepository.findByCode(request.planCode())
            .orElseThrow(() -> new NotFoundException("Plan not found"));

        String payerEmail = request.payerEmail();
        if (payerEmail == null || payerEmail.isBlank()) {
            payerEmail = tenant.getSlug() + "@argenticommerce.local";
        }

        MercadoPagoClient.CreatedSubscription createdSubscription = mercadoPagoClient.createSubscription(tenant, plan, payerEmail);

        TenantSubscription subscription = tenantSubscriptionRepository.findByTenantId(tenantId).orElseGet(TenantSubscription::new);
        subscription.setTenantId(tenantId);
        subscription.setPlanId(plan.getId());
        subscription.setMercadoPagoSubscriptionId(createdSubscription.subscriptionId());
        subscription.setStatus(mapStatus(createdSubscription.status()));
        subscription.setCurrentPeriodEnd(createdSubscription.currentPeriodEnd());
        subscription = tenantSubscriptionRepository.save(subscription);

        tenant.setSubscriptionStatus(subscription.getStatus());

        return new TenantSubscriptionResponse(tenantId, plan.getCode(), subscription.getStatus(), subscription.getCurrentPeriodEnd());
    }

    public TenantSubscriptionResponse currentTenantSubscription() {
        UUID tenantId = tenantGuard.requireTenantId();
        TenantSubscription subscription = tenantSubscriptionRepository.findByTenantId(tenantId).orElse(null);
        if (subscription == null) {
            Tenant tenant = tenantService.getById(tenantId);
            String status = tenant.getSubscriptionStatus() == null || tenant.getSubscriptionStatus().isBlank()
                ? "TRIAL"
                : tenant.getSubscriptionStatus();
            return new TenantSubscriptionResponse(tenantId, "starter", status, null);
        }

        SubscriptionPlan plan = subscriptionPlanRepository.findById(subscription.getPlanId())
            .orElseThrow(() -> new NotFoundException("Plan not found"));
        return new TenantSubscriptionResponse(tenantId, plan.getCode(), subscription.getStatus(), subscription.getCurrentPeriodEnd());
    }

    public boolean hasPanelAccess(UUID tenantId) {
        return tenantSubscriptionRepository.findByTenantId(tenantId)
            .map(subscription -> {
                if ("ACTIVE".equalsIgnoreCase(subscription.getStatus()) || "TRIAL".equalsIgnoreCase(subscription.getStatus())) {
                    return subscription.getCurrentPeriodEnd() == null || subscription.getCurrentPeriodEnd().isAfter(OffsetDateTime.now());
                }
                return false;
            })
            .orElse(true);
    }

    private String mapStatus(String mpStatus) {
        if (mpStatus == null) {
            return "ACTIVE";
        }
        return switch (mpStatus.toLowerCase()) {
            case "authorized", "active" -> "ACTIVE";
            case "paused", "past_due" -> "PAST_DUE";
            case "cancelled", "canceled" -> "CANCELED";
            default -> "TRIAL";
        };
    }
}
