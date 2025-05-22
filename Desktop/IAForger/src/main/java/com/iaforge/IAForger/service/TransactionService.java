package com.iaforge.IAForger.service;

import com.iaforge.IAForger.DTO.Transaction.TransactionRequestDTO;
import com.iaforge.IAForger.DTO.Transaction.TransactionResponseDTO;
import com.iaforge.IAForger.exception.InvalidTransactionTypeException;
import com.iaforge.IAForger.exception.InsufficientFundsException;
import com.iaforge.IAForger.model.Transaction;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.repository.TransactionRepository;
import com.iaforge.IAForger.repository.UserRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponseDTO processTransaction(@NotNull TransactionRequestDTO request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setAmount(request.getAmount());
        transaction.setType(request.getTransactionType());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setReferenceId(UUID.randomUUID().toString());

        try {
            switch (request.getTransactionType().toUpperCase()) {
                case "DEPOSIT":
                    user.setBalance(user.getBalance() + request.getAmount());
                    transaction.setStatus("COMPLETED");
                    break;

                case "WITHDRAW":
                    if(user.getBalance() < request.getAmount()) {
                        throw new InsufficientFundsException("Saldo insuficiente para saque");
                    }
                    user.setBalance(user.getBalance() - request.getAmount());
                    transaction.setStatus("COMPLETED");
                    break;

                default:
                    throw new InvalidTransactionTypeException("Tipo de transação inválido");
            }

            userRepository.save(user);
            transactionRepository.save(transaction);

            return new TransactionResponseDTO(
                    transaction.getReferenceId(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getTimestamp(),
                    transaction.getStatus(),
                    user.getBalance()
            );

        } catch (Exception ex) {
            transaction.setStatus("FAILED");
            transactionRepository.save(transaction);
            throw ex;
        }
    }

    public Double getBalance(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));
        return user.getBalance();
    }

    public List<TransactionResponseDTO> getTransactionHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        return transactionRepository.findByUserOrderByTimestampDesc(user).stream()
                .map(t -> new TransactionResponseDTO(
                        t.getReferenceId(),
                        t.getType(),
                        t.getAmount(),
                        t.getTimestamp(),
                        t.getStatus(),
                        null // Não inclui saldo no histórico
                ))
                .collect(Collectors.toList());
    }
}