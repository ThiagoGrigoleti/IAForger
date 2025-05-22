package com.iaforge.IAForger.controller;

import com.iaforge.IAForger.DTO.Transaction.TransactionRequestDTO;
import com.iaforge.IAForger.DTO.Transaction.TransactionResponseDTO;
import com.iaforge.IAForger.service.TransactionService;
import jakarta.validation.Valid;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<TransactionResponseDTO> processTransaction(
            @RequestBody @Valid TransactionRequestDTO request,
            @AuthenticationPrincipal @NotNull UserDetails userDetails) {

        TransactionResponseDTO response = transactionService.processTransaction(
                request,
                userDetails.getUsername()
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/balance")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<Double> getBalance(
            @AuthenticationPrincipal @NotNull UserDetails userDetails) {

        return ResponseEntity.ok(
                transactionService.getBalance(userDetails.getUsername())
        );
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactionHistory(
            @AuthenticationPrincipal @NotNull UserDetails userDetails) {

        return ResponseEntity.ok(
                transactionService.getTransactionHistory(userDetails.getUsername())
        );
    }
}