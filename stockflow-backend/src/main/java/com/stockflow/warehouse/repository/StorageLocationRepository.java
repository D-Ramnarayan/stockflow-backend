package com.stockflow.warehouse.repository;

import com.stockflow.warehouse.entity.StorageLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface StorageLocationRepository extends JpaRepository<StorageLocation, UUID> {
    boolean existsByWarehouseIdAndCodeIgnoreCase(UUID warehouseId, String code);
    boolean existsByWarehouseIdAndCodeIgnoreCaseAndIdNot(UUID warehouseId, String code, UUID id);

    Page<StorageLocation> findAllByWarehouseId(UUID warehouseId, Pageable pageable);
    Optional<StorageLocation> findByIdAndWarehouseId(UUID id, UUID warehouseId);

    @Query("""
            SELECT l FROM StorageLocation l
            WHERE l.warehouse.id = :warehouseId
              AND (:keyword IS NULL OR
                   LOWER(l.code) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<StorageLocation> searchWithinWarehouse(
            @Param("warehouseId") UUID warehouseId,
            @Param("keyword") String keyword,
            Pageable pageable);
}
