package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.OrderEntity;
import com.argenticommerce.platform.domain.SubscriptionPlan;
import com.argenticommerce.platform.domain.Tenant;
import java.time.OffsetDateTime;
import java.util.List;

public interface MercadoPagoClient {

    CheckoutPreference createCheckoutPreference(OrderEntity order, List<CheckoutItem> items, String successUrl, String failureUrl, String pendingUrl);

    CreatedPlan createPlan(SubscriptionPlan plan);

    CreatedSubscription createSubscription(Tenant tenant, SubscriptionPlan plan, String payerEmail);

    record CheckoutItem(String title, int quantity, java.math.BigDecimal unitPrice) {
    }

    record CheckoutPreference(String preferenceId, String initPoint) {
    }

    record CreatedPlan(String planId) {
    }

    record CreatedSubscription(String subscriptionId, String status, OffsetDateTime currentPeriodEnd) {
    }
}
