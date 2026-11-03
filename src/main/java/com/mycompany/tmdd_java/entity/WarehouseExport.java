package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse_exports")
public class WarehouseExport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String exportCode;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(nullable = false, length = 100)
    private String shippingProvider;

    @Column(length = 50)
    private String trackingCode;

    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    private LocalDateTime exportDate;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToOne(mappedBy = "warehouseExport", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private DeliveryNote deliveryNote;

    public WarehouseExport() {
    }

    public WarehouseExport(String exportCode, Order order, Shop shop, String shippingProvider, String trackingCode) {
        this.exportCode = exportCode;
        this.order = order;
        this.shop = shop;
        this.shippingProvider = shippingProvider;
        this.trackingCode = trackingCode;
        this.status = "PENDING";
        this.exportDate = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }

    public void createPackagingOrder() {
        this.status = "PACKED";
    }

    public void handOverToCarrier() {
        this.status = "DISPATCHED";
    }

    public void completeExport() {
        this.status = "COMPLETED";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getExportCode() {
        return exportCode;
    }

    public void setExportCode(String exportCode) {
        this.exportCode = exportCode;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    public String getShippingProvider() {
        return shippingProvider;
    }

    public void setShippingProvider(String shippingProvider) {
        this.shippingProvider = shippingProvider;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public void setTrackingCode(String trackingCode) {
        this.trackingCode = trackingCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getExportDate() {
        return exportDate;
    }

    public void setExportDate(LocalDateTime exportDate) {
        this.exportDate = exportDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public DeliveryNote getDeliveryNote() {
        return deliveryNote;
    }

    public void setDeliveryNote(DeliveryNote deliveryNote) {
        this.deliveryNote = deliveryNote;
    }
}
