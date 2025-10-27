package com.medistore.medistore.dto;

import com.medistore.medistore.model.Role;

public class RegisterRequest {
    private String fullName;
    private String emailId;      // preferred
    private String email;        // UI might send "email"; we normalize
    private String country;
    private String mobileNo;
    private String username;     // optional; else derived from email
    private String password;
    private String confirmPassword;
    private Role role;           // ADMIN/PHARMACIST/STAFF

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmailId() { return emailId != null ? emailId : email; }
    public void setEmailId(String emailId) { this.emailId = emailId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
