package com.costume.rental.app.model;

import com.google.gson.annotations.SerializedName;

public class User {
    
    @SerializedName("id")
    private int id;  // Backend returns integer ID
    
    @SerializedName(value = "username", alternate = {"email", "name"})
    private String username;  // Backend uses "username" not "email" or "name"
    
    @SerializedName("role")
    private String role;
    
    // Token is not in User object from backend, but we set it manually
    private String token;
    
    public User() {
    }
    
    public User(int id, String username, String role, String token) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.token = token;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    // Backwards compatibility - return username as name/email
    public String getName() {
        return username;
    }
    
    public String getEmail() {
        return username;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
}
