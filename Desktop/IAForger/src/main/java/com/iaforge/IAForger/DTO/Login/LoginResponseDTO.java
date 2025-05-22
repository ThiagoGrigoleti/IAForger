package com.iaforge.IAForger.DTO.Login;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;

public class LoginResponseDTO {

    private boolean success;
    private String message;
    private String token;
    private LocalDateTime timestamp;

    // Construtor privado para forçar uso dos métodos estáticos
    private LoginResponseDTO(boolean success, String message, String token) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.timestamp = LocalDateTime.now(); // Define o timestamp automaticamente
    }

    // Factory method para sucesso
    @Contract("_ -> new")
    public static @NotNull LoginResponseDTO success(String token) {
        return new LoginResponseDTO(true, "Autenticação bem-sucedida", token);
    }

    // Factory method para erro
    @Contract("_ -> new")
    public static @NotNull LoginResponseDTO error(String message) {
        return new LoginResponseDTO(false, message, null);
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}