package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.OrderStatus;
import com.argenticommerce.platform.domain.PaymentWebhookEvent;
import com.argenticommerce.platform.dto.WebhookAck;
import com.argenticommerce.platform.exception.ForbiddenException;
import com.argenticommerce.platform.repository.PaymentWebhookEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WebhookService {

    private final PaymentWebhookEventRepository webhookEventRepository;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;
    private final String webhookSecret;

    public WebhookService(
        PaymentWebhookEventRepository webhookEventRepository,
        OrderService orderService,
        ObjectMapper objectMapper,
        @Value("${mercadopago.webhook-secret:}") String webhookSecret
    ) {
        this.webhookEventRepository = webhookEventRepository;
        this.orderService = orderService;
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
    }

    @Transactional
    public WebhookAck processMercadoPagoEvent(String eventId, String signatureHeader, String payload) {
        if (eventId == null || eventId.isBlank()) {
            eventId = checksum(payload);
        }

        if (!webhookSecret.isBlank()) {
            validateSignature(payload, signatureHeader);
        }

        if (webhookEventRepository.existsByExternalEventId(eventId)) {
            return new WebhookAck(true, true);
        }

        PaymentWebhookEvent event = new PaymentWebhookEvent();
        event.setProvider("MERCADO_PAGO");
        event.setExternalEventId(eventId);
        event.setPayload(payload);
        webhookEventRepository.save(event);

        applyOrderStatus(payload);
        return new WebhookAck(true, false);
    }

    private void applyOrderStatus(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            String externalReference = textOrNull(root, "external_reference");
            String status = textOrNull(root, "status");

            if (externalReference == null && root.has("data")) {
                externalReference = textOrNull(root.get("data"), "external_reference");
            }
            if (status == null && root.has("data")) {
                status = textOrNull(root.get("data"), "status");
            }

            if (externalReference != null && status != null) {
                orderService.updateOrderStatus(externalReference, mapStatus(status));
            }
        } catch (Exception ignored) {
            // Keep webhook processing robust even if payload shape changes.
        }
    }

    private String textOrNull(JsonNode node, String key) {
        return node != null && node.has(key) && !node.get(key).isNull() ? node.get(key).asText() : null;
    }

    private OrderStatus mapStatus(String status) {
        return switch (status.toLowerCase()) {
            case "approved", "accredited", "paid" -> OrderStatus.PAID;
            case "rejected", "cancelled", "canceled", "failed" -> OrderStatus.FAILED;
            default -> OrderStatus.PENDING;
        };
    }

    private void validateSignature(String payload, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new ForbiddenException("Missing webhook signature");
        }
        String expected = hmacSha256Hex(payload, webhookSecret);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), signatureHeader.trim().getBytes(StandardCharsets.UTF_8))) {
            throw new ForbiddenException("Invalid webhook signature");
        }
    }

    private String hmacSha256Hex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot validate webhook signature", ex);
        }
    }

    private String checksum(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot hash webhook payload", ex);
        }
    }
}