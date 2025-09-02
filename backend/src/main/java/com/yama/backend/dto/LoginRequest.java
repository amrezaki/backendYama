package com.yama.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    
    // Can login with either username, email, or telephone
    private String username;
    
    private String email;
    
    private String telephone;
    
    @NotBlank(message = "Le mot de passe est requis")
    private String password;
    
    // Constructors
    public LoginRequest() {}
    
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    public LoginRequest(String username, String email, String telephone, String password) {
        this.username = username;
        this.email = email;
        this.telephone = telephone;
        this.password = password;
    }
    
    // Getters and Setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getTelephone() {
        return telephone;
    }
    
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
} 