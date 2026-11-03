package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "warranty_cards")
public class WarrantyCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String warrantyCardCode;

    @Column(nullable = false, unique = true, length = 100)
    private String serialNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "warrantyCard", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RepairTicket> repairTickets = new ArrayList<>();

    public WarrantyCard() {
    }

    public WarrantyCard(String warrantyCardCode, String serialNumber, Product product, OrderItem orderItem, User customer, LocalDate startDate, LocalDate endDate) {
        this.warrantyCardCode = warrantyCardCode;
        this.serialNumber = serialNumber;
        this.product = product;
        this.orderItem = orderItem;
        this.customer = customer;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // Derived logic: isValid
    public boolean isValid() {
        return "ACTIVE".equalsIgnoreCase(this.status) && (endDate != null && !LocalDate.now().isAfter(endDate));
    }

    public int getRemainingDays() {
        if (endDate == null) return 0;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), endDate);
        return (int) Math.max(0, days);
    }

    public void extendWarranty(int months) {
        if (this.endDate != null) {
            this.endDate = this.endDate.plusMonths(months);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWarrantyCardCode() {
        return warrantyCardCode;
    }

    public void setWarrantyCardCode(String warrantyCardCode) {
        this.warrantyCardCode = warrantyCardCode;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }

    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public User getCustomer() {
        return customer;
    }

    public void setCustomer(User customer) {
        this.customer = customer;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<RepairTicket> getRepairTickets() {
        return repairTickets;
    }

    public void setRepairTickets(List<RepairTicket> repairTickets) {
        this.repairTickets = repairTickets;
    }
}
