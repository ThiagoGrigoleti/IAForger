package com.iaforge.IAForger.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ProductGeneral {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long price;
    private String name;
    private String description;
    private String category;

    //Getters e Setters
    public void setId(Long id) {this.id = id;}
    public Long getId() {return id;}
    public Long getPrice() {return price;}
    public String getCategory() {return category;}
    public String getDescription() {return description;}
    public String getName() {return name;}
    public void setCategory(String category) {this.category = category;}
    public void setDescription(String description) {this.description = description;}
    public void setName(String name) {this.name = name;}
    public void setPrice(Long price) {this.price = price;}

}
