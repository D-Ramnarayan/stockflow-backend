package com.stockflow.warehouse.controller;

import com.stockflow.warehouse.dto.CreateStorageLocationRequest;
import com.stockflow.warehouse.dto.StorageLocationResponse;
import com.stockflow.warehouse.dto.UpdateStorageLocationRequest;
import com.stockflow.warehouse.service.StorageLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/warehouses/{warehouseId}/locations")
@RequiredArgsConstructor
public class StorageLocationController {
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "code", "locationType", "active", "createdAt", "updatedAt");

    private final StorageLocationService locationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StorageLocationResponse createLocation(
            @PathVariable UUID warehouseId,
            @Valid @RequestBody CreateStorageLocationRequest request) {
        return locationService.createLocation(warehouseId, request);
    }

    @GetMapping
    public Page<StorageLocationResponse> getLocations(
            @PathVariable UUID warehouseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") String direction) {
        return locationService.getLocations(warehouseId, buildPageable(page, size, sort, direction));
    }

    @GetMapping("/{locationId}")
    public StorageLocationResponse getLocationById(
            @PathVariable UUID warehouseId,
            @PathVariable UUID locationId) {
        return locationService.getLocationById(warehouseId, locationId);
    }

    @PutMapping("/{locationId}")
    public StorageLocationResponse updateLocation(
            @PathVariable UUID warehouseId,
            @PathVariable UUID locationId,
            @Valid @RequestBody UpdateStorageLocationRequest request) {
        return locationService.updateLocation(warehouseId, locationId, request);
    }

    @GetMapping("/search")
    public Page<StorageLocationResponse> searchLocations(
            @PathVariable UUID warehouseId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") String direction) {
        return locationService.searchLocations(warehouseId, keyword, buildPageable(page, size, sort, direction));
    }

    @PatchMapping("/{locationId}/activate")
    public StorageLocationResponse activateLocation(
            @PathVariable UUID warehouseId,
            @PathVariable UUID locationId) {
        return locationService.activateLocation(warehouseId, locationId);
    }

    @PatchMapping("/{locationId}/deactivate")
    public StorageLocationResponse deactivateLocation(
            @PathVariable UUID warehouseId,
            @PathVariable UUID locationId) {
        return locationService.deactivateLocation(warehouseId, locationId);
    }

    private Pageable buildPageable(int page, int size, String sort, String direction) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : Math.min(size, MAX_PAGE_SIZE);
        String sortProperty = SORTABLE_FIELDS.contains(sort) ? sort : "name";
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.valueOf(direction.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            sortDirection = Sort.Direction.ASC;
        }
        return PageRequest.of(safePage, safeSize, Sort.by(sortDirection, sortProperty));
    }
}
