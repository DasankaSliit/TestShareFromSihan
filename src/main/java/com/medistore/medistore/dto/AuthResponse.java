package com.medistore.medistore.dto;

public class AuthResponse {
    private String token;
    private Long id;
    private String fullName;
    private String emailId;
    private String role;

    public AuthResponse() {}
    public AuthResponse(String token) { this.token = token; }
    public AuthResponse(String token, Long id, String fullName, String emailId, String role) {
        this.token = token; this.id = id; this.fullName = fullName; this.emailId = emailId; this.role = role;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmailId() { return emailId; }
    public String getRole() { return role; }
}
