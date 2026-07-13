package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.OrderEntity;
import com.argenticommerce.platform.domain.SubscriptionPlan;
import com.argenticommerce.platform.domain.Tenant;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(prefix = "sgdev.mercadolibre", name = "enabled", havingValue = "true")
public class SgdevMercadoLibreClient implements MercadoPagoClient {

    private final RestClient restClient;
    private final String notificationUrl;
    private final String publicBaseUrl;

    public SgdevMercadoLibreClient(
        RestClient.Builder restClientBuilder,
        @Value("${sgdev.mercadolibre.base-url}") String baseUrl,
        @Value("${sgdev.mercadolibre.service-token:}") String serviceToken,
        @Value("${sgdev.mercadolibre.notification-url:}") String notificationUrl,
        @Value("${sgdev.mercadolibre.public-base-url:http://localhost:3000}") String publicBaseUrl
    ) {
        RestClient.Builder builder = restClientBuilder.baseUrl(baseUrl);
        if (serviceToken != null && !serviceToken.isBlank()) {
            builder.defaultHeader("X-SGDEV-Service-Token", serviceToken);
        }
        this.restClient = builder.build();
        this.notificationUrl = notificationUrl == null ? "" : notificationUrl;
        this.publicBaseUrl = stripTrailingSlash(publicBaseUrl);
    }

    @Override
    public CheckoutPreference createCheckoutPreference(
        OrderEntity order,
        List<CheckoutItem> items,
        String successUrl,
        String failureUrl,
        String pendingUrl
    ) {
        List<Map<String, Object>> checkoutItems = items.stream()
            .map(item -> Map.<String, Object>of(
                "title", item.title(),
                "quantity", item.quantity(),
                "unit_price", item.unitPrice(),
                "currency_id", "ARS"
            ))
            .toList();

        Map<String, Object> request = mutableRequest(
            "items", checkoutItems,
            "payer_email", order.getBuyerEmail(),
            "external_reference", order.getExternalReference(),
            "success_url", successUrl,
            "failure_url", failureUrl,
            "pending_url", pendingUrl,
            "metadata", Map.of(
                "tenant_id", order.getTenantId().toString(),
                "order_id", order.getId().toString()
            )
        );
        if (!notificationUrl.isBlank()) {
            request.put("notification_url", notificationUrl);
        }

        CheckoutResponse response = restClient.post()
            .uri("/v1/payments/checkout/preferences")
            .body(request)
            .retrieve()
            .body(CheckoutResponse.class);

        return new CheckoutPreference(required(response.preferenceId(), "preference_id"), required(response.initPoint(), "init_point"));
    }

    @Override
    public CreatedPlan createPlan(SubscriptionPlan plan) {
        Map<String, Object> request = Map.of(
            "reason", plan.getName(),
            "amount", plan.getAmount(),
            "currency_id", "ARS",
            "frequency", 1,
            "frequency_type", normalizeFrequency(plan.getIntervalType()),
            "back_url", publicBaseUrl + "/seller?subscription=plan",
            "external_reference", plan.getCode()
        );

        PlanResponse response = restClient.post()
            .uri("/v1/payments/subscription-plans")
            .body(request)
            .retrieve()
            .body(PlanResponse.class);

        return new CreatedPlan(required(response.providerPlanId(), "provider_plan_id"));
    }

    @Override
    public CreatedSubscription createSubscription(Tenant tenant, SubscriptionPlan plan, String payerEmail) {
        Map<String, Object> request = mutableRequest(
            "provider_plan_id", plan.getMercadoPagoPlanId(),
            "reason", plan.getName(),
            "external_reference", tenant.getId().toString(),
            "payer_email", payerEmail,
            "back_url", publicBaseUrl + "/seller?subscription=return",
            "status", "pending"
        );

        SubscriptionResponse response = restClient.post()
            .uri("/v1/payments/subscriptions")
            .body(request)
            .retrieve()
            .body(SubscriptionResponse.class);

        OffsetDateTime currentPeriodEnd = parsePeriodEnd(response.currentPeriodEnd());
        return new CreatedSubscription(
            required(response.providerSubscriptionId(), "provider_subscription_id"),
            response.status() == null ? "pending" : response.status(),
            currentPeriodEnd
        );
    }

    private static String normalizeFrequency(String intervalType) {
        if (intervalType == null) {
            return "months";
        }
        return switch (intervalType.toLowerCase()) {
            case "day", "daily", "days" -> "days";
            case "week", "weekly", "weeks" -> "weeks";
            case "year", "yearly", "years" -> "years";
            default -> "months";
        };
    }

    private static OffsetDateTime parsePeriodEnd(String value) {
        if (value == null || value.isBlank()) {
            return OffsetDateTime.now().plusMonths(1);
        }
        return OffsetDateTime.parse(value);
    }

    private static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("MercadoLibre service response missing " + fieldName);
        }
        return value;
    }

    private static String stripTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static Map<String, Object> mutableRequest(Object... pairs) {
        java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            Object value = pairs[i + 1];
            if (value != null) {
                map.put((String) pairs[i], value);
            }
        }
        return map;
    }

    private record CheckoutResponse(
        @JsonProperty("preference_id") String preferenceId,
        @JsonProperty("init_point") String initPoint
    ) {
    }

    private record PlanResponse(
        @JsonProperty("provider_plan_id") String providerPlanId,
        @JsonProperty("status") String status,
        @JsonProperty("init_point") String initPoint
    ) {
    }

    private record SubscriptionResponse(
        @JsonProperty("provider_subscription_id") String providerSubscriptionId,
        @JsonProperty("status") String status,
        @JsonProperty("current_period_end") String currentPeriodEnd,
        @JsonProperty("init_point") String initPoint
    ) {
    }
}
