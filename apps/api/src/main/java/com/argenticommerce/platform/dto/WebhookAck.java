package com.argenticommerce.platform.dto;

public record WebhookAck(
    boolean accepted,
    boolean duplicated
) {
}