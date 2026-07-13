package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.WebhookAck;
import com.argenticommerce.platform.service.WebhookService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments/webhooks")
public class PaymentWebhookController {

    private final WebhookService webhookService;

    public PaymentWebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping(value = "/mercadopago", consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebhookAck mercadoPago(
        @RequestParam(name = "id", required = false) String eventId,
        @RequestHeader(name = "x-signature", required = false) String signature,
        @RequestBody String payload,
        HttpServletRequest request
    ) {
        String inferredEventId = eventId != null ? eventId : request.getHeader("x-event-id");
        return webhookService.processMercadoPagoEvent(inferredEventId, signature, payload);
    }
}