package com.iaforge.IAForger.model;


import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.iaforge.IAForger.model.ProductGeneral;
import com.iaforge.IAForger.model.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@JsonPOJOBuilder
@Table(name = "purchases")
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductGeneral product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private LocalDateTime purchaseDate;


    public enum PurchaseStatus {PENDING, COMPLETED, FAILED, REFUNDED}
}
