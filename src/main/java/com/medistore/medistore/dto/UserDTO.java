package com.medistore.medistore.dto;

import java.time.Instant;

public class UserDTO {
    private Long id;
    private String fullName;
    private String emailId;
    private String country;
    private String mobileNo;
    private Instant createdAt;

    public UserDTO() {}
    public UserDTO(Long id, String fullName, String emailId, String country, String mobileNo, Instant createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.emailId = emailId;
        this.country = country;
        this.mobileNo = mobileNo;
        this.createdAt = createdAt;
    }
    public Long getId() {
        return id;
    }
    public String getFullName() {
        return fullName;
    }
    public String getEmailId() {
        return emailId;
    }
    public String getCountry() {
        return country;
    }
    public String getMobileNo() {
        return mobileNo;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}

