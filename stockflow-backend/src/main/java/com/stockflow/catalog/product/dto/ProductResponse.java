package com.stockflow.catalog.product.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String sku,
        String description,
        UUID categoryId,
        String categoryName,
        BigDecimal price,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
