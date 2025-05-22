package com.iaforge.IAForger.DTO.Transaction;


import java.time.LocalDateTime;


public class TransactionResponseDTO {
    private final String transactionId;
    private final String type;
    private final Double amount;
    private final LocalDateTime timestamp;
    private final String status;
    private final Double newBalance;

    public TransactionResponseDTO(String transactionId, String type, Double amount,
                                  LocalDateTime timestamp, String status, Double newBalance) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.status = status;
        this.newBalance = newBalance;
    }
}