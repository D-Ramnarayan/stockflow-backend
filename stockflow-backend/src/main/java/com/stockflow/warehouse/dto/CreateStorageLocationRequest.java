package com.stockflow.warehouse.dto;

import com.stockflow.warehouse.entity.StorageLocationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateStorageLocationRequest(
        @NotBlank(message = "Location code is required")
        @Size(max = 50, message = "Location code must not exceed 50 characters")
        String code,
        @Size(max = 100, message = "Location name must not exceed 100 characters")
        String name,
        @NotNull(message = "Location type is required")
        StorageLocationType locationType
) {}
