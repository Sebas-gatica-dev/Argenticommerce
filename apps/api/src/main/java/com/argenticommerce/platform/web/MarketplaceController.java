package com.argenticommerce.platform.web;

import com.argenticommerce.platform.service.MarketplaceOAuthService;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/marketplace")
public class MarketplaceController {

    private final MarketplaceOAuthService marketplaceOAuthService;

    public MarketplaceController(MarketplaceOAuthService marketplaceOAuthService) {
        this.marketplaceOAuthService = marketplaceOAuthService;
    }

    @GetMapping("/oauth/connect-url")
    @PreAuthorize("hasAuthority('TENANT:FEATURE_FLAGS:WRITE') or hasAuthority('TENANT:PRODUCT:WRITE')")
    public Map<String, String> connectUrl() {
        return Map.of("url", marketplaceOAuthService.buildConnectUrl());
    }

    @GetMapping("/oauth/callback")
    public Map<String, String> callback(@RequestParam String code, @RequestParam String state) {
        return Map.of("message", marketplaceOAuthService.handleCallback(code, state));
    }
}