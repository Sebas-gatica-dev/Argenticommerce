package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.FeatureFlag;
import com.argenticommerce.platform.dto.FeatureFlagResponse;
import com.argenticommerce.platform.dto.FeatureFlagUpdateRequest;
import com.argenticommerce.platform.exception.ForbiddenException;
import com.argenticommerce.platform.repository.FeatureFlagRepository;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeatureFlagService {

    private final FeatureFlagRepository featureFlagRepository;
    private final TenantGuard tenantGuard;
    private final SubscriptionService subscriptionService;

    public FeatureFlagService(
        FeatureFlagRepository featureFlagRepository,
        TenantGuard tenantGuard,
        SubscriptionService subscriptionService
    ) {
        this.featureFlagRepository = featureFlagRepository;
        this.tenantGuard = tenantGuard;
        this.subscriptionService = subscriptionService;
    }

    public boolean isEnabled(UUID tenantId, String key) {
        return featureFlagRepository.findByTenantIdAndKey(tenantId, key).map(FeatureFlag::isEnabled).orElse(false);
    }

    @PreAuthorize("hasAuthority('TENANT:FEATURE_FLAGS:WRITE')")
    public List<FeatureFlagResponse> listCurrentTenantFlags() {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        return featureFlagRepository.findByTenantId(tenantId).stream().map(flag -> new FeatureFlagResponse(flag.getKey(), flag.isEnabled())).toList();
    }

    @PreAuthorize("hasAuthority('TENANT:FEATURE_FLAGS:WRITE')")
    @Transactional
    public FeatureFlagResponse upsertCurrentTenantFlag(FeatureFlagUpdateRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        FeatureFlag flag = featureFlagRepository.findByTenantIdAndKey(tenantId, request.key()).orElseGet(() -> {
            FeatureFlag fresh = new FeatureFlag();
            fresh.setTenantId(tenantId);
            fresh.setKey(request.key());
            return fresh;
        });
        flag.setEnabled(request.enabled());
        flag = featureFlagRepository.save(flag);
        return new FeatureFlagResponse(flag.getKey(), flag.isEnabled());
    }

    private void assertPanelAccess(UUID tenantId) {
        if (!subscriptionService.hasPanelAccess(tenantId)) {
            throw new ForbiddenException("Tenant subscription is not active");
        }
    }
}
