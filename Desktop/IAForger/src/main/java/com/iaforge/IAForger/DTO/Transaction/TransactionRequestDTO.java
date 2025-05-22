package com.iaforge.IAForger.DTO.Transaction;

import jakarta.validation.constraints.*;

public class TransactionRequestDTO {
    @NotNull(message = "Valor não pode ser nulo")
    @Positive(message = "Valor deve ser positivo")
    private Double amount;

    @NotBlank(message = "Tipo de transação é obrigatório")
    private String transactionType; // DEPOSIT ou WITHDRAW

    // Getters e Setters
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
}