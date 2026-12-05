package com.stockflow.warehouse.controller;

import com.stockflow.warehouse.dto.CreateWarehouseRequest;
import com.stockflow.warehouse.dto.UpdateWarehouseRequest;
import com.stockflow.warehouse.dto.WarehouseResponse;
import com.stockflow.warehouse.service.WarehouseService;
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
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "code", "city", "state", "country", "active", "createdAt", "updatedAt");

    private final WarehouseService warehouseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WarehouseResponse createWarehouse(@Valid @RequestBody CreateWarehouseRequest request) {
        return warehouseService.createWarehouse(request);
    }

    @GetMapping
    public Page<WarehouseResponse> getAllWarehouses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") String direction) {
        return warehouseService.getAllWarehouses(buildPageable(page, size, sort, direction));
    }

    @GetMapping("/{id}")
    public WarehouseResponse getWarehouseById(@PathVariable UUID id) {
        return warehouseService.getWarehouseById(id);
    }

    @PutMapping("/{id}")
    public WarehouseResponse updateWarehouse(@PathVariable UUID id, @Valid @RequestBody UpdateWarehouseRequest request) {
        return warehouseService.updateWarehouse(id, request);
    }

    @GetMapping("/search")
    public Page<WarehouseResponse> searchWarehouses(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") String direction) {
        return warehouseService.searchWarehouses(keyword, buildPageable(page, size, sort, direction));
    }

    @PatchMapping("/{id}/activate")
    public WarehouseResponse activateWarehouse(@PathVariable UUID id) {
        return warehouseService.activateWarehouse(id);
    }

    @PatchMapping("/{id}/deactivate")
    public WarehouseResponse deactivateWarehouse(@PathVariable UUID id) {
        return warehouseService.deactivateWarehouse(id);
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
