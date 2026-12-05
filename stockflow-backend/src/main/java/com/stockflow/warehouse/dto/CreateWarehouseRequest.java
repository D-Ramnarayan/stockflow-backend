package com.stockflow.warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWarehouseRequest(
        @NotBlank(message = "Warehouse code is required")
        @Size(max = 50, message = "Warehouse code must not exceed 50 characters")
        String code,
        @NotBlank(message = "Warehouse name is required")
        @Size(max = 150, message = "Warehouse name must not exceed 150 characters")
        String name,
        String address,
        @Size(max = 100) String city,
        @Size(max = 100) String state,
        @Size(max = 100) String country,
        @Size(max = 20, message = "Postal code must not exceed 20 characters") String postalCode
) {}
