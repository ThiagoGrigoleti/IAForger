package com.iaforge.IAForger.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private String password;
    private String role;

    public User(String name, String email, String role, String password) {
        this.username = name;
        this.email = email;
        this.role = role;
        this.password = password;
    }

    //Getters e Setters
    public Long getId() {return id;}
    public String getEmail() {return email;}
    public String getPassword() {return password;}
    public String getRole() {return role;}
    public String getUsername() {return username;}
    public void setEmail(String email) {this.email = email;}
    public void setId(Long id) {this.id = id;}
    public void setPassword(String password) {this.password = password;}
    public void setRole(String role) {this.role = role;}
    public void setUsername(String username) {this.username = username;}
}

