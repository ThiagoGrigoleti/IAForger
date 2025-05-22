package com.iaforge.IAForger.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// PurchaseRequest.java

public class PurchaseRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    @NotBlank(message = "Payment token is required")
    private String paymentToken;
}

// PurchaseResponse.java


public class PurchaseResponse {
    private Long id;
    private String productName;
    private String userEmail;
    private LocalDateTime purchaseDate;
    private String status;
    private String transactionId;
    private Double amountPaid;
    private String downloadUrl; // URL para download do produto
}