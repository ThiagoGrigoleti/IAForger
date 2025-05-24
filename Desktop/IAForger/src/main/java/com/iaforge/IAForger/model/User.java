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
    //  private String password;
    private String hash_password;
    private String salt_password;
    private String role;

    public User() {}

    public void setUserFinal_password(String hash_password, String salt_password) {
        this.hash_password = hash_password;
        this.salt_password = salt_password;
    }

    public void  setUser(String name, String email, String role) {
        this.username = name;
        this.email = email;
        this.role = role;
    }

    //Getters e Setters
    public Long getId() {return id;}
    public String getEmail() {return email;}
    //  public String getPassword() {return password;}
    public String getHash_password() {return hash_password;}
    public String getSalt_password() {return salt_password;}
    public String getRole() {return role;}
    public String getUsername() {return username;}
    public void setEmail(String email) {this.email = email;}
    public void setId(Long id) {this.id = id;}
    //  public void setPassword(String password) {this.password = password;}
    public void setHash_password(String hash_password) {this.hash_password = hash_password;}
    public void setSalt_password(String salt_password) {this.salt_password = salt_password;}
    public void setRole(String role) {this.role = role;}
    public void setUsername(String username) {this.username = username;}
}

