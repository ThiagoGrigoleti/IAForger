package com.iaforge.IAForger.DTO.Purchase;

import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;

public class PurchaseResponseDTO {

    private boolean success;
    private String message;
    private String transactionId;
    private String productName;
    private Double productPrice;
    private String downloadUrl;
    private LocalDateTime downloadExpiry;
    private Double newBalance;


    private PurchaseResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.downloadExpiry = LocalDateTime.now().plusHours(24); // Expira em 24h
    }

    public static @NotNull PurchaseResponseDTO success(
            String transactionId,
            String productName,
            Double productPrice,
            String downloadUrl,
            Double newBalance
    ) {
        PurchaseResponseDTO response = new PurchaseResponseDTO(true, "Compra realizada com sucesso");
        response.transactionId = transactionId;
        response.productName = productName;
        response.productPrice = productPrice;
        response.downloadUrl = downloadUrl;
        response.newBalance = newBalance;
        return response;
    }

    // Método de fábrica para erro
    public static PurchaseResponseDTO error(String message) {
        return new PurchaseResponseDTO(false, message);
    }

    // Getters (sem setters para imutabilidade)
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getProductName() {
        return productName;
    }

    public Double getProductPrice() {
        return productPrice;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public LocalDateTime getDownloadExpiry() {
        return downloadExpiry;
    }

    public Double getNewBalance() {
        return newBalance;
    }
}