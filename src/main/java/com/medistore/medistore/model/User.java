package com.medistore.medistore.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="full_name")
    private String fullName;

    @Column(unique = true)
    private String emailId;

    private String country;

    @Column(name="mobile_no")
    private String mobileNo;

    @Column(name="set_password")
    private String setPassword;

    @Column(name="confirm_password")
    private String confirmPassword;

    @Column(name="created_at")
    private Instant createdAt = Instant.now();

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; } public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmailId() { return emailId; } public void setEmailId(String emailId) { this.emailId = emailId; }
    public String getCountry() { return country; } public void setCountry(String country) { this.country = country; }
    public String getMobileNo() { return mobileNo; } public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public String getSetPassword() { return setPassword; } public void setSetPassword(String setPassword) { this.setPassword = setPassword; }
    public String getConfirmPassword() { return confirmPassword; } public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public Instant getCreatedAt() { return createdAt; } public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
