package com.argenticommerce.platform.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FeatureIdeasController {

    @GetMapping("/public/feature-ideas")
    public Map<String, Object> ideas() {
        return Map.of(
            "implemented", java.util.List.of(
                "Layout templates A/B/C with dynamic sections",
                "Bulk inflation pricing by category/tag",
                "Break-glass + impersonation audit trail",
                "Tenant feature flags",
                "Webhook idempotency"
            ),
            "roadmapModules", java.util.List.of(
                "A/B testing for storefront sections",
                "SEO title/description generator",
                "Abandoned cart recovery",
                "WhatsApp order notifications",
                "Cohort analytics"
            )
        );
    }
}