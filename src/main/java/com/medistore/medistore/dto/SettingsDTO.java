package com.medistore.medistore.dto;

import java.math.BigDecimal;

public class SettingsDTO {
    // combine both sections (handy for GET /api/settings)
    public String pharmacyName;
    public String licenseNumber;
    public String address;
    public String phoneNumber;
    public String emailAddress;
    public Integer establishedYear;
    public String description;

    public String timezone;
    public String language;
    public String currency;
    public BigDecimal taxRatePercent;
    public Integer lowStockThreshold;
    public Integer expiryWarningDays;
    public Boolean automaticBackup;
    public Boolean alertAlwaysSummary;
}
