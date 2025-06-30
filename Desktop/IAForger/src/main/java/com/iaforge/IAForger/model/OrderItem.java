package com.iaforge.IAForger.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private ProductGeneral product;

    private Integer quantity;

    private BigDecimal unitPriceAtSale;
    private BigDecimal totalItemPrice;

    public OrderItem() {}

    public OrderItem(Order order, ProductGeneral product, Integer quantity, BigDecimal unitPriceAtSale) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.unitPriceAtSale = unitPriceAtSale;
        this.totalItemPrice = unitPriceAtSale.multiply(new BigDecimal(quantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public ProductGeneral getProduct() {
        return product;
    }

    public void setProduct(ProductGeneral product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        if (this.unitPriceAtSale != null) {
            this.totalItemPrice = this.unitPriceAtSale.multiply(new BigDecimal(quantity));
        }
    }

    public BigDecimal getUnitPriceAtSale() {
        return unitPriceAtSale;
    }

    public void setUnitPriceAtSale(BigDecimal unitPriceAtSale) {
        this.unitPriceAtSale = unitPriceAtSale;
        if (this.quantity != null) {
            this.totalItemPrice = unitPriceAtSale.multiply(new BigDecimal(quantity));
        }
    }

    public BigDecimal getTotalItemPrice() {
        return totalItemPrice;
    }

    public void setTotalItemPrice(BigDecimal totalItemPrice) {
        this.totalItemPrice = totalItemPrice;
    }
}