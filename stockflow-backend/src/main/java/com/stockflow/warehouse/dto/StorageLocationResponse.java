package com.stockflow.warehouse.dto;

import com.stockflow.warehouse.entity.StorageLocationType;

import java.time.Instant;
import java.util.UUID;

public record StorageLocationResponse(
        UUID id,
        UUID warehouseId,
        String code,
        String name,
        StorageLocationType locationType,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
