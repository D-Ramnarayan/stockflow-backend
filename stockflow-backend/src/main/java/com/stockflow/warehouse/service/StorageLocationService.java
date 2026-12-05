package com.stockflow.warehouse.service;

import com.stockflow.common.exception.ConflictException;
import com.stockflow.common.exception.ResourceNotFoundException;
import com.stockflow.warehouse.dto.CreateStorageLocationRequest;
import com.stockflow.warehouse.dto.StorageLocationResponse;
import com.stockflow.warehouse.dto.UpdateStorageLocationRequest;
import com.stockflow.warehouse.entity.StorageLocation;
import com.stockflow.warehouse.entity.Warehouse;
import com.stockflow.warehouse.mapper.StorageLocationMapper;
import com.stockflow.warehouse.repository.StorageLocationRepository;
import com.stockflow.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StorageLocationService {
    private final StorageLocationRepository locationRepository;
    private final WarehouseRepository warehouseRepository;
    private final StorageLocationMapper locationMapper;

    @Transactional
    public StorageLocationResponse createLocation(UUID warehouseId, CreateStorageLocationRequest request) {
        Warehouse warehouse = findActiveWarehouse(warehouseId);
        String code = request.code().trim();
        if (locationRepository.existsByWarehouseIdAndCodeIgnoreCase(warehouseId, code)) {
            throw new ConflictException("Location already exists in warehouse " + warehouseId + " with code: " + code);
        }
        StorageLocation location = locationMapper.toEntity(request);
        location.setWarehouse(warehouse);
        location.setCode(code);
        location.setName(request.name() == null ? null : request.name().trim());
        try {
            return locationMapper.toResponse(locationRepository.save(location));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Location already exists in warehouse " + warehouseId + " with code: " + code);
        }
    }

    public Page<StorageLocationResponse> getLocations(UUID warehouseId, Pageable pageable) {
        findWarehouse(warehouseId);
        return locationRepository.findAllByWarehouseId(warehouseId, pageable).map(locationMapper::toResponse);
    }

    public StorageLocationResponse getLocationById(UUID warehouseId, UUID locationId) {
        findWarehouse(warehouseId);
        return locationMapper.toResponse(findLocation(warehouseId, locationId));
    }

    @Transactional
    public StorageLocationResponse updateLocation(UUID warehouseId, UUID locationId, UpdateStorageLocationRequest request) {
        Warehouse warehouse = findActiveWarehouse(warehouseId);
        StorageLocation location = findLocation(warehouseId, locationId);
        String code = request.code().trim();
        if (locationRepository.existsByWarehouseIdAndCodeIgnoreCaseAndIdNot(warehouseId, code, locationId)) {
            throw new ConflictException("Another location already exists in warehouse " + warehouseId + " with code: " + code);
        }
        locationMapper.updateEntity(request, location);
        location.setWarehouse(warehouse);
        location.setCode(code);
        location.setName(request.name() == null ? null : request.name().trim());
        try {
            return locationMapper.toResponse(locationRepository.save(location));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Another location already exists in warehouse " + warehouseId + " with code: " + code);
        }
    }

    public Page<StorageLocationResponse> searchLocations(UUID warehouseId, String keyword, Pageable pageable) {
        findWarehouse(warehouseId);
        String normalized = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return locationRepository.searchWithinWarehouse(warehouseId, normalized, pageable).map(locationMapper::toResponse);
    }

    @Transactional
    public StorageLocationResponse activateLocation(UUID warehouseId, UUID locationId) {
        Warehouse warehouse = findActiveWarehouse(warehouseId);
        StorageLocation location = findLocation(warehouseId, locationId);
        location.setWarehouse(warehouse);
        location.setActive(true);
        return locationMapper.toResponse(locationRepository.save(location));
    }

    @Transactional
    public StorageLocationResponse deactivateLocation(UUID warehouseId, UUID locationId) {
        findWarehouse(warehouseId);
        StorageLocation location = findLocation(warehouseId, locationId);
        location.setActive(false);
        return locationMapper.toResponse(locationRepository.save(location));
    }

    private Warehouse findWarehouse(UUID warehouseId) {
        return warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
    }

    private Warehouse findActiveWarehouse(UUID warehouseId) {
        Warehouse warehouse = findWarehouse(warehouseId);
        if (!warehouse.isActive()) {
            throw new ConflictException("Warehouse is inactive: " + warehouseId);
        }
        return warehouse;
    }

    private StorageLocation findLocation(UUID warehouseId, UUID locationId) {
        return locationRepository.findByIdAndWarehouseId(locationId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Storage location not found with ID: " + locationId + " under warehouse: " + warehouseId));
    }
}
