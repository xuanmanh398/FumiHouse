package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.WarrantyCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarrantyCardRepository extends JpaRepository<WarrantyCard, Long> {
    Optional<WarrantyCard> findByWarrantyCardCode(String warrantyCardCode);
    Optional<WarrantyCard> findBySerialNumber(String serialNumber);
    List<WarrantyCard> findByCustomerId(Long customerId);

    @Query("SELECT DISTINCT wc FROM WarrantyCard wc " +
           "LEFT JOIN FETCH wc.product p " +
           "LEFT JOIN FETCH wc.customer c " +
           "LEFT JOIN FETCH wc.orderItem oi " +
           "LEFT JOIN FETCH oi.order o " +
           "ORDER BY wc.id DESC")
    List<WarrantyCard> findAllWithDetails();

    @Query("SELECT DISTINCT wc FROM WarrantyCard wc " +
           "LEFT JOIN FETCH wc.product p " +
           "LEFT JOIN FETCH wc.orderItem oi " +
           "LEFT JOIN FETCH oi.order o " +
           "WHERE wc.customer.id = :customerId " +
           "ORDER BY wc.id DESC")
    List<WarrantyCard> findByCustomerIdWithDetails(@Param("customerId") Long customerId);
}
