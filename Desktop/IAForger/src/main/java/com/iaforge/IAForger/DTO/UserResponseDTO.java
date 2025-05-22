package com.iaforge.IAForger.DTO;

import com.iaforge.IAForger.model.UserRole;
import com.iaforge.IAForger.roles.UserRole;

import java.util.Set;

public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private Double balance;
    private Set<UserRole> roles;

    public UserResponseDTO() {}

    public UserResponseDTO(Long id, String username, String email,
                           Double balance, Set<com.iaforge.IAForger.roles.UserRole> roles) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.balance = balance;
        this.roles = roles;
    }

    // Getters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Double getBalance() { return balance; }
    public Set<UserRole> getRoles() { return roles; }

    // Setters (opcional para atualizações)
    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setBalance(Double balance) { this.balance = balance; }
    public void setRoles(Set<UserRole> roles) { this.roles = roles; }
}