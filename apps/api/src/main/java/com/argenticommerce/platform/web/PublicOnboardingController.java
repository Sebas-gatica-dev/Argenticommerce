package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.RegisterSellerRequest;
import com.argenticommerce.platform.dto.TenantResponse;
import com.argenticommerce.platform.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicOnboardingController {

    private final TenantService tenantService;

    public PublicOnboardingController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping("/register-seller")
    public TenantResponse registerSeller(@Valid @RequestBody RegisterSellerRequest request) {
        return tenantService.registerSeller(request);
    }
}