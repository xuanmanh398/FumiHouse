package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.WarehouseExport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseExportRepository extends JpaRepository<WarehouseExport, Long> {
    Optional<WarehouseExport> findByExportCode(String exportCode);
    Optional<WarehouseExport> findByOrderId(Long orderId);
    List<WarehouseExport> findByShopId(Long shopId);

    @Query("SELECT DISTINCT w FROM WarehouseExport w LEFT JOIN FETCH w.order o LEFT JOIN FETCH w.shop s ORDER BY w.id DESC")
    List<WarehouseExport> findAllWithDetails();
}
