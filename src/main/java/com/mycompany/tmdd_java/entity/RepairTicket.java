package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_tickets")
public class RepairTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String ticketCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warranty_card_id", nullable = false)
    private WarrantyCard warrantyCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id")
    private User technician;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String issueDescription;

    @Column(nullable = false, length = 50)
    private String warrantyType = "FREE";

    @Column(precision = 12, scale = 2)
    private BigDecimal repairCost = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String status = "RECEIVED";

    private LocalDateTime receiveDate = LocalDateTime.now();
    private LocalDateTime completedDate;

    public RepairTicket() {
    }

    public RepairTicket(String ticketCode, WarrantyCard warrantyCard, String issueDescription, String warrantyType, BigDecimal repairCost) {
        this.ticketCode = ticketCode;
        this.warrantyCard = warrantyCard;
        this.issueDescription = issueDescription;
        this.warrantyType = warrantyType != null ? warrantyType : "FREE";
        this.repairCost = repairCost != null ? repairCost : BigDecimal.ZERO;
        this.status = "RECEIVED";
        this.receiveDate = LocalDateTime.now();
    }

    public void assignTechnician(User tech) {
        this.technician = tech;
        this.status = "INSPECTING";
    }

    public void finishRepair() {
        this.status = "COMPLETED";
        this.completedDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public WarrantyCard getWarrantyCard() {
        return warrantyCard;
    }

    public void setWarrantyCard(WarrantyCard warrantyCard) {
        this.warrantyCard = warrantyCard;
    }

    public User getTechnician() {
        return technician;
    }

    public void setTechnician(User technician) {
        this.technician = technician;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getWarrantyType() {
        return warrantyType;
    }

    public void setWarrantyType(String warrantyType) {
        this.warrantyType = warrantyType;
    }

    public BigDecimal getRepairCost() {
        return repairCost;
    }

    public void setRepairCost(BigDecimal repairCost) {
        this.repairCost = repairCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getReceiveDate() {
        return receiveDate;
    }

    public void setReceiveDate(LocalDateTime receiveDate) {
        this.receiveDate = receiveDate;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
    }
}
