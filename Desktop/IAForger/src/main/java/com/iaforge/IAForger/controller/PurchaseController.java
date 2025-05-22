package com.iaforge.IAForger.controller;

import com.iaforge.IAForger.DTO.Purchase.PurchaseRequestDTO;
import com.iaforge.IAForger.DTO.Purchase.PurchaseResponseDTO;
import com.iaforge.IAForger.exceptions.InsufficientBalanceException;
import com.iaforge.IAForger.exceptions.ResourceNotFoundException;
import com.iaforge.IAForger.service.PurchaseService;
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
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PurchaseResponseDTO> createPurchase(
            @RequestBody @Valid PurchaseRequestDTO request,
            @AuthenticationPrincipal @NotNull UserDetails userDetails) {

        try {
            PurchaseResponseDTO response = purchaseService.processPurchase(
                    request,
                    userDetails.getUsername()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (InsufficientBalanceException ex) {
            return ResponseEntity
                    .badRequest()
                    .body(PurchaseResponseDTO.error(ex.getMessage()));

        } catch (ResourceNotFoundException ex) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(PurchaseResponseDTO.error(ex.getMessage()));
        }
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<PurchaseResponseDTO>> getPurchaseHistory(
            @AuthenticationPrincipal @NotNull UserDetails userDetails) {

        List<PurchaseResponseDTO> history = purchaseService.getUserPurchaseHistory(
                userDetails.getUsername()
        );

        return ResponseEntity.ok(history);
    }
}