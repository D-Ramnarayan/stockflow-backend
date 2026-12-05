package com.stockflow.warehouse.repository;

import com.stockflow.warehouse.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    @Query("""
            SELECT w FROM Warehouse w
            WHERE (:keyword IS NULL OR
                   LOWER(w.code) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(w.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Warehouse> search(@Param("keyword") String keyword, Pageable pageable);
}
