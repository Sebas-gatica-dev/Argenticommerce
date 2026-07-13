package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.PaymentWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentWebhookEventRepository extends JpaRepository<PaymentWebhookEvent, Long> {
    boolean existsByExternalEventId(String externalEventId);
}