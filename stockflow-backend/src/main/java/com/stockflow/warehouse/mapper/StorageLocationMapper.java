package com.stockflow.warehouse.mapper;

import com.stockflow.warehouse.dto.CreateStorageLocationRequest;
import com.stockflow.warehouse.dto.StorageLocationResponse;
import com.stockflow.warehouse.dto.UpdateStorageLocationRequest;
import com.stockflow.warehouse.entity.StorageLocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StorageLocationMapper {
    @Mapping(source = "warehouse.id", target = "warehouseId")
    StorageLocationResponse toResponse(StorageLocation location);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "warehouse", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    StorageLocation toEntity(CreateStorageLocationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "warehouse", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateStorageLocationRequest request, @MappingTarget StorageLocation location);
}
