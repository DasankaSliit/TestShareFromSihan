package com.medistore.medistore.dto;

import jakarta.validation.constraints.*;

public class UpdateSettingsRequest {
    // Pharmacy Info
    @Size(max = 200) public String pharmacyName;
    @Size(max = 100) public String licenseNumber;
    @Size(max = 512) public String address;
    @Size(max = 30)  public String phoneNumber;
    @Email @Size(max = 120) public String emailAddress;
    @Min(1800) @Max(2100) public Integer establishedYear;
    @Size(max = 1000) public String description;

    // System
    @Size(max = 80)  public String timezone;
    @Size(max = 80)  public String language;
    @Size(max = 12)  public String currency;

    @DecimalMin("0.0") @DecimalMax("100.0")
    public Double taxRate;

    @Min(0) @Max(100000)
    public Integer lowStockThreshold;

    @Min(0) @Max(365)
    public Integer expiryWarningDays;

    public Boolean automaticBackup;

    // Notifications
    public Boolean alertEnabled;
    public Boolean alertAlwaysSummary;
    @Email @Size(max = 120)
    public String alertEmailTo;
}
