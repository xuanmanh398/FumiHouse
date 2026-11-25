package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.DeliveryNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryNoteRepository extends JpaRepository<DeliveryNote, Long> {
    Optional<DeliveryNote> findByDeliveryNoteCode(String deliveryNoteCode);
    Optional<DeliveryNote> findByWarehouseExportId(Long warehouseExportId);

    @Query("SELECT DISTINCT d FROM DeliveryNote d LEFT JOIN FETCH d.warehouseExport w LEFT JOIN FETCH w.order o ORDER BY d.id DESC")
    List<DeliveryNote> findAllWithDetails();
}
