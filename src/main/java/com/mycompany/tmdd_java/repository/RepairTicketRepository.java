package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.RepairTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepairTicketRepository extends JpaRepository<RepairTicket, Long> {
    Optional<RepairTicket> findByTicketCode(String ticketCode);
    List<RepairTicket> findByWarrantyCardId(Long warrantyCardId);
    List<RepairTicket> findByTechnicianId(Long technicianId);
}
