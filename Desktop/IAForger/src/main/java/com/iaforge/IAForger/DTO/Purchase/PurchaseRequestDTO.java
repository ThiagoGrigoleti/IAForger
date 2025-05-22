package com.iaforge.IAForger.DTO.Purchase;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PurchaseRequestDTO {

    @NotNull(message = "O ID do produto é obrigatório")
    private Long productId;

    @NotBlank(message = "O método de pagamento é obrigatório")
    private String paymentMethod;

    @NotBlank(message = "O token de pagamento é obrigatório")
    private String paymentToken; // Token do cartão/stripe/etc

    // Construtor padrão (obrigatório para frameworks)
    public PurchaseRequestDTO() {}

    // Construtor com campos
    public PurchaseRequestDTO(Long productId, String paymentMethod, String paymentToken) {
        this.productId = productId;
        this.paymentMethod = paymentMethod;
        this.paymentToken = paymentToken;
    }

    // Getters e Setters
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentToken() {
        return paymentToken;
    }

    public void setPaymentToken(String paymentToken) {
        this.paymentToken = paymentToken;
    }
}