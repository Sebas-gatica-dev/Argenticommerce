package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.PaymentWebhookEvent;
import com.argenticommerce.platform.dto.WebhookAck;
import com.argenticommerce.platform.repository.PaymentWebhookEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class WebhookServiceTest {

    @Test
    void shouldProcessWebhookIdempotently() {
        PaymentWebhookEventRepository repository = Mockito.mock(PaymentWebhookEventRepository.class);
        OrderService orderService = Mockito.mock(OrderService.class);

        Mockito.when(repository.existsByExternalEventId("evt-1")).thenReturn(false);

        WebhookService service = new WebhookService(repository, orderService, new ObjectMapper(), "");
        WebhookAck ack = service.processMercadoPagoEvent("evt-1", null, "{\"external_reference\":\"ord_123\",\"status\":\"approved\"}");

        Assertions.assertTrue(ack.accepted());
        Assertions.assertFalse(ack.duplicated());

        ArgumentCaptor<PaymentWebhookEvent> captor = ArgumentCaptor.forClass(PaymentWebhookEvent.class);
        Mockito.verify(repository).save(captor.capture());
        Mockito.verify(orderService).updateOrderStatus("ord_123", com.argenticommerce.platform.domain.OrderStatus.PAID);
    }

    @Test
    void shouldSkipDuplicateWebhook() {
        PaymentWebhookEventRepository repository = Mockito.mock(PaymentWebhookEventRepository.class);
        OrderService orderService = Mockito.mock(OrderService.class);

        Mockito.when(repository.existsByExternalEventId("evt-2")).thenReturn(true);

        WebhookService service = new WebhookService(repository, orderService, new ObjectMapper(), "");
        WebhookAck ack = service.processMercadoPagoEvent("evt-2", null, "{}");

        Assertions.assertTrue(ack.accepted());
        Assertions.assertTrue(ack.duplicated());
        Mockito.verify(repository, Mockito.never()).save(Mockito.any());
        Mockito.verifyNoInteractions(orderService);
    }
}