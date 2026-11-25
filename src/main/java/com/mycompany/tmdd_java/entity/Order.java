package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private User staff;

    @Column(nullable = false, length = 100)
    private String recipientName;

    @Column(nullable = false, length = 20)
    private String recipientPhone;

    @Column(nullable = false, length = 255)
    private String shippingAddress;

    @Column(name = "delivery_address_snapshot", length = 255)
    private String deliveryAddressSnapshot;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal truckShippingFee = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(length = 50)
    private String voucherCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private WarehouseExport warehouseExport;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<>();

    private LocalDateTime orderDate = LocalDateTime.now();

    public Order() {
    }

    public Order(User customer, String recipientName, String recipientPhone, String shippingAddress, String note, BigDecimal totalAmount) {
        this.customer = customer;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.shippingAddress = shippingAddress;
        this.deliveryAddressSnapshot = shippingAddress;
        this.note = note;
        this.totalAmount = totalAmount;
        this.truckShippingFee = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.status = OrderStatus.PENDING;
        this.orderDate = LocalDateTime.now();
    }

    public Order(User customer, String recipientName, String recipientPhone, String shippingAddress, String note, BigDecimal totalAmount, BigDecimal discountAmount, String voucherCode) {
        this.customer = customer;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.shippingAddress = shippingAddress;
        this.deliveryAddressSnapshot = shippingAddress;
        this.note = note;
        this.totalAmount = totalAmount;
        this.truckShippingFee = BigDecimal.ZERO;
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        this.voucherCode = voucherCode;
        this.status = OrderStatus.PENDING;
        this.orderDate = LocalDateTime.now();
    }

    // Business Methods from Class Diagram
    public BigDecimal calculateTotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        if (items != null) {
            for (OrderItem it : items) {
                if (it.getSubtotal() != null) {
                    subtotal = subtotal.add(it.getSubtotal());
                }
            }
        }
        BigDecimal fee = truckShippingFee != null ? truckShippingFee : BigDecimal.ZERO;
        BigDecimal disc = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal finalVal = subtotal.add(fee).subtract(disc);
        return finalVal.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : finalVal;
    }

    public void confirm() {
        this.status = OrderStatus.CONFIRMED;
    }

    public void cancel(String reason) {
        this.status = OrderStatus.CANCELLED;
        if (reason != null && !reason.trim().isEmpty()) {
            this.note = (this.note == null ? "" : this.note + " | ") + "Lý do hủy: " + reason;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getCustomer() {
        return customer;
    }

    public void setCustomer(User customer) {
        this.customer = customer;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
        if (this.deliveryAddressSnapshot == null) {
            this.deliveryAddressSnapshot = shippingAddress;
        }
    }

    public String getDeliveryAddressSnapshot() {
        return deliveryAddressSnapshot != null ? deliveryAddressSnapshot : shippingAddress;
    }

    public void setDeliveryAddressSnapshot(String deliveryAddressSnapshot) {
        this.deliveryAddressSnapshot = deliveryAddressSnapshot;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTruckShippingFee() {
        return truckShippingFee != null ? truckShippingFee : BigDecimal.ZERO;
    }

    public void setTruckShippingFee(BigDecimal truckShippingFee) {
        this.truckShippingFee = truckShippingFee;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount != null ? discountAmount : BigDecimal.ZERO;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(String voucherCode) {
        this.voucherCode = voucherCode;
    }

    public BigDecimal getFinalAmount() {
        BigDecimal total = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        BigDecimal fee = truckShippingFee != null ? truckShippingFee : BigDecimal.ZERO;
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal finalVal = total.add(fee).subtract(discount);
        return finalVal.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : finalVal;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public WarehouseExport getWarehouseExport() {
        return warehouseExport;
    }

    public void setWarehouseExport(WarehouseExport warehouseExport) {
        this.warehouseExport = warehouseExport;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public User getStaff() {
        return staff;
    }

    public void setStaff(User staff) {
        this.staff = staff;
    }
}