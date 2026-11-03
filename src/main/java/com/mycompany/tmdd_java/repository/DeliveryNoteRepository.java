package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.DeliveryNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeliveryNoteRepository extends JpaRepository<DeliveryNote, Long> {
    Optional<DeliveryNote> findByDeliveryNoteCode(String deliveryNoteCode);
    Optional<DeliveryNote> findByWarehouseExportId(Long warehouseExportId);
}
