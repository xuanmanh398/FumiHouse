package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_notes")
public class DeliveryNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String deliveryNoteCode;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_export_id", nullable = false, unique = true)
    private WarehouseExport warehouseExport;

    private LocalDate estimatedDeliveryDate;

    @Column(nullable = false, length = 100)
    private String driverName;

    @Column(nullable = false, length = 30)
    private String truckLicensePlate;

    @Column(columnDefinition = "TEXT")
    private String deliveryNotes;

    @Column(nullable = false, length = 30)
    private String status = "SCHEDULED";

    private LocalDateTime createdAt = LocalDateTime.now();

    public DeliveryNote() {
    }

    public DeliveryNote(String deliveryNoteCode, WarehouseExport warehouseExport, LocalDate estimatedDeliveryDate, String driverName, String truckLicensePlate, String deliveryNotes) {
        this.deliveryNoteCode = deliveryNoteCode;
        this.warehouseExport = warehouseExport;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
        this.driverName = driverName;
        this.truckLicensePlate = truckLicensePlate;
        this.deliveryNotes = deliveryNotes;
        this.status = "SCHEDULED";
        this.createdAt = LocalDateTime.now();
    }

    public void updateDeliveryStatus(String newStatus) {
        this.status = newStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeliveryNoteCode() {
        return deliveryNoteCode;
    }

    public void setDeliveryNoteCode(String deliveryNoteCode) {
        this.deliveryNoteCode = deliveryNoteCode;
    }

    public WarehouseExport getWarehouseExport() {
        return warehouseExport;
    }

    public void setWarehouseExport(WarehouseExport warehouseExport) {
        this.warehouseExport = warehouseExport;
    }

    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getTruckLicensePlate() {
        return truckLicensePlate;
    }

    public void setTruckLicensePlate(String truckLicensePlate) {
        this.truckLicensePlate = truckLicensePlate;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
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
}
