package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.OrderEntity;
import com.argenticommerce.platform.domain.SubscriptionPlan;
import com.argenticommerce.platform.domain.Tenant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "sgdev.mercadolibre", name = "enabled", havingValue = "false", matchIfMissing = true)
public class MockMercadoPagoClient implements MercadoPagoClient {

    @Override
    public CheckoutPreference createCheckoutPreference(OrderEntity order, List<CheckoutItem> items, String successUrl, String failureUrl, String pendingUrl) {
        String preferenceId = "pref_" + UUID.randomUUID();
        String initPoint = successUrl + "?mockMp=1&external_reference=" + order.getExternalReference();
        return new CheckoutPreference(preferenceId, initPoint);
    }

    @Override
    public CreatedPlan createPlan(SubscriptionPlan plan) {
        return new CreatedPlan("plan_" + UUID.randomUUID());
    }

    @Override
    public CreatedSubscription createSubscription(Tenant tenant, SubscriptionPlan plan, String payerEmail) {
        return new CreatedSubscription("sub_" + UUID.randomUUID(), "authorized", OffsetDateTime.now().plusMonths(1));
    }
}
