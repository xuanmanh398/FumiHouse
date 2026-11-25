package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.RepairTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepairTicketRepository extends JpaRepository<RepairTicket, Long> {
    Optional<RepairTicket> findByTicketCode(String ticketCode);
    List<RepairTicket> findByWarrantyCardId(Long warrantyCardId);
    List<RepairTicket> findByTechnicianId(Long technicianId);

    @Query("SELECT DISTINCT rt FROM RepairTicket rt " +
           "LEFT JOIN FETCH rt.warrantyCard wc " +
           "LEFT JOIN FETCH wc.product p " +
           "LEFT JOIN FETCH wc.customer c " +
           "LEFT JOIN FETCH rt.technician t " +
           "ORDER BY rt.id DESC")
    List<RepairTicket> findAllWithDetails();

    @Query("SELECT DISTINCT rt FROM RepairTicket rt " +
           "LEFT JOIN FETCH rt.warrantyCard wc " +
           "LEFT JOIN FETCH wc.product p " +
           "LEFT JOIN FETCH rt.technician t " +
           "WHERE wc.customer.id = :customerId " +
           "ORDER BY rt.id DESC")
    List<RepairTicket> findByCustomerIdWithDetails(@Param("customerId") Long customerId);
}
