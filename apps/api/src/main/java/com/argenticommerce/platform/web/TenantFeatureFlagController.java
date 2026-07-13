package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.FeatureFlagResponse;
import com.argenticommerce.platform.dto.FeatureFlagUpdateRequest;
import com.argenticommerce.platform.service.FeatureFlagService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/feature-flags")
public class TenantFeatureFlagController {

    private final FeatureFlagService featureFlagService;

    public TenantFeatureFlagController(FeatureFlagService featureFlagService) {
        this.featureFlagService = featureFlagService;
    }

    @GetMapping
    public List<FeatureFlagResponse> list() {
        return featureFlagService.listCurrentTenantFlags();
    }

    @PutMapping
    public FeatureFlagResponse upsert(@Valid @RequestBody FeatureFlagUpdateRequest request) {
        return featureFlagService.upsertCurrentTenantFlag(request);
    }
}