package com.iaforge.IAForger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.JOINED)
public class ProductGeneral {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be positive or zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @NotBlank(message = "Category is required")
    @Column(nullable = false)
    private String category;

    // Constructors
    public ProductGeneral() {}
    
    public ProductGeneral(BigDecimal price, String name, String description, String category) {
        this.price = price;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    //Getters e Setters
    public void setId(Long id) {this.id = id;}
    public Long getId() {return id;}
    public BigDecimal getPrice() {return price;}
    public String getCategory() {return category;}
    public String getDescription() {return description;}
    public String getName() {return name;}
    public void setCategory(String category) {this.category = category;}
    public void setDescription(String description) {this.description = description;}
    public void setName(String name) {this.name = name;}
    public void setPrice(BigDecimal price) {this.price = price;}
}
