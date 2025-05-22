package com.iaforge.IAForger.model;

import jakarta.persistence.*;


import java.time.LocalDateTime;

@Entity
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private ProductGeneral product;

    private String transactionId;
    private LocalDateTime purchaseDate;
}