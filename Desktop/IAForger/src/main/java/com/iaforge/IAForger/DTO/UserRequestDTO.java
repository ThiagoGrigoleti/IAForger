package com.iaforge.IAForger.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UserRequestDTO {
    @NotBlank(message = "Password cannot be blank")
    private String password;

    @NotNull(message = "User ID cannot be null")
    private Long userID;

    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    // Construtor padrão (obrigatório para frameworks como Spring)
    public UserRequestDTO() {
    }

    // Construtor com todos os campos
    public UserRequestDTO(String password, Long userID, String fullName) {
        this.password = password;
        this.userID = userID;
        this.fullName = fullName;
    }

    // Getters e Setters
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getUserID() {
        return userID;
    }

    public void setUserID(Long userID) {
        this.userID = userID;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // toString() para logging/debug
    @Override
    public String toString() {
        return "UserRequestDTO{" +
                "password='[PROTECTED]'" +
                ", userID=" + userID +
                ", fullName='" + fullName + '\'' +
                '}';
    }
}