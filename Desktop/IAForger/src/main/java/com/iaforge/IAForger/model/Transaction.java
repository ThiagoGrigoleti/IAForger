package com.iaforge.IAForger.model;

import jakarta.persistence.*;


import java.time.LocalDateTime;

@Entity

public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Double amount;
    private String type; // DEPOSIT, WITHDRAWAL, PURCHASE, SALE
    private LocalDateTime timestamp;
    private String status; // COMPLETED, FAILED, PENDING
    private String referenceId; // ID externo (ex: transação bancária)
}