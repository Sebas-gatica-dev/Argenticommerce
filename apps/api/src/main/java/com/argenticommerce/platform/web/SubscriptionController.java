package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.CreatePlanRequest;
import com.argenticommerce.platform.dto.CreateTenantSubscriptionRequest;
import com.argenticommerce.platform.dto.TenantSubscriptionResponse;
import com.argenticommerce.platform.service.SubscriptionService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/platform/subscription-plans")
    @PreAuthorize("hasAuthority('PLATFORM:SUBSCRIPTION:WRITE')")
    public Map<String, Object> createPlan(@Valid @RequestBody CreatePlanRequest request) {
        var plan = subscriptionService.createPlan(request);
        return Map.of(
            "id", plan.getId(),
            "code", plan.getCode(),
            "name", plan.getName(),
            "amount", plan.getAmount(),
            "intervalType", plan.getIntervalType(),
            "mercadoPagoPlanId", plan.getMercadoPagoPlanId()
        );
    }

    @PostMapping("/tenant/subscription")
    public TenantSubscriptionResponse subscribe(@Valid @RequestBody CreateTenantSubscriptionRequest request) {
        return subscriptionService.subscribeCurrentTenant(request);
    }

    @GetMapping("/tenant/subscription")
    public TenantSubscriptionResponse current() {
        return subscriptionService.currentTenantSubscription();
    }
}