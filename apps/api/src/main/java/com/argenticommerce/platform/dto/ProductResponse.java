package com.argenticommerce.platform.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
    UUID id,
    String name,
    String description,
    BigDecimal basePrice,
    BigDecimal currentPrice,
    int stock,
    boolean visible,
    String category,
    List<String> tags,
    List<String> imageUrls
) {
}