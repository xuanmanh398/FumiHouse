package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.WarrantyCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarrantyCardRepository extends JpaRepository<WarrantyCard, Long> {
    Optional<WarrantyCard> findByWarrantyCardCode(String warrantyCardCode);
    Optional<WarrantyCard> findBySerialNumber(String serialNumber);
    List<WarrantyCard> findByCustomerId(Long customerId);
}
