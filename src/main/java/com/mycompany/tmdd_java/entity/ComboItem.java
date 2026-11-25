package com.mycompany.tmdd_java.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "combo_items")
public class ComboItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "combo_id", nullable = false)
    private Product combo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sub_product_id", nullable = false)
    private Product subProduct;

    @Column(nullable = false)
    private Integer quantity = 1;

    private String notes;

    public ComboItem() {
    }

    public ComboItem(Product combo, Product subProduct, Integer quantity, String notes) {
        this.combo = combo;
        this.subProduct = subProduct;
        this.quantity = quantity != null ? quantity : 1;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getCombo() {
        return combo;
    }

    public void setCombo(Product combo) {
        this.combo = combo;
    }

    public Product getSubProduct() {
        return subProduct;
    }

    public void setSubProduct(Product subProduct) {
        this.subProduct = subProduct;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ComboItem that = (ComboItem) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
