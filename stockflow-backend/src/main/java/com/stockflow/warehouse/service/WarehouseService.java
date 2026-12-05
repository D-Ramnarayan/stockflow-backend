package com.stockflow.warehouse.service;

import com.stockflow.common.exception.ConflictException;
import com.stockflow.common.exception.ResourceNotFoundException;
import com.stockflow.warehouse.dto.CreateWarehouseRequest;
import com.stockflow.warehouse.dto.UpdateWarehouseRequest;
import com.stockflow.warehouse.dto.WarehouseResponse;
import com.stockflow.warehouse.entity.Warehouse;
import com.stockflow.warehouse.mapper.WarehouseMapper;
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
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request) {
        String code = request.code().trim();
        if (warehouseRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Warehouse already exists with code: " + code);
        }
        Warehouse warehouse = warehouseMapper.toEntity(request);
        warehouse.setCode(code);
        warehouse.setName(request.name().trim());
        try {
            return warehouseMapper.toResponse(warehouseRepository.save(warehouse));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Warehouse already exists with code: " + code);
        }
    }

    public Page<WarehouseResponse> getAllWarehouses(Pageable pageable) {
        return warehouseRepository.findAll(pageable).map(warehouseMapper::toResponse);
    }

    public WarehouseResponse getWarehouseById(UUID id) {
        return warehouseMapper.toResponse(findWarehouseById(id));
    }

    @Transactional
    public WarehouseResponse updateWarehouse(UUID id, UpdateWarehouseRequest request) {
        Warehouse warehouse = findWarehouseById(id);
        String code = request.code().trim();
        if (warehouseRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new ConflictException("Another warehouse already exists with code: " + code);
        }
        warehouseMapper.updateEntity(request, warehouse);
        warehouse.setCode(code);
        warehouse.setName(request.name().trim());
        try {
            return warehouseMapper.toResponse(warehouseRepository.save(warehouse));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Another warehouse already exists with code: " + code);
        }
    }

    public Page<WarehouseResponse> searchWarehouses(String keyword, Pageable pageable) {
        String normalized = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return warehouseRepository.search(normalized, pageable).map(warehouseMapper::toResponse);
    }

    @Transactional
    public WarehouseResponse activateWarehouse(UUID id) {
        Warehouse warehouse = findWarehouseById(id);
        warehouse.setActive(true);
        return warehouseMapper.toResponse(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse deactivateWarehouse(UUID id) {
        Warehouse warehouse = findWarehouseById(id);
        warehouse.setActive(false);
        return warehouseMapper.toResponse(warehouseRepository.save(warehouse));
    }

    private Warehouse findWarehouseById(UUID id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + id));
    }
}
