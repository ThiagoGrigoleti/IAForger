package com.iaforge.IAForger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "product_models")
public class ProductModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Model name is required")
    @Column(nullable = false)
    private String modelName;
    
    @NotBlank(message = "Version is required")
    @Column(nullable = false)
    private String version;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @NotNull(message = "Training status is required")
    @Column(nullable = false)
    private Boolean isTrained = false;
    
    @PositiveOrZero(message = "Accuracy must be positive or zero")
    private Double accuracy;
    
    // Constructors
    public ProductModel() {}
    
    public ProductModel(String modelName, String version, String description, Boolean isTrained, Double accuracy) {
        this.modelName = modelName;
        this.version = version;
        this.description = description;
        this.isTrained = isTrained;
        this.accuracy = accuracy;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Boolean getIsTrained() { return isTrained; }
    public void setIsTrained(Boolean isTrained) { this.isTrained = isTrained; }
    
    public Double getAccuracy() { return accuracy; }
    public void setAccuracy(Double accuracy) { this.accuracy = accuracy; }
}
