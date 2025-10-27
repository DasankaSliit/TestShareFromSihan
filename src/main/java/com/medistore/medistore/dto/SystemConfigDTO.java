package com.medistore.medistore.dto;

import java.math.BigDecimal;

public class SystemConfigDTO {
    public String timezone;
    public String language;
    public String currency;
    public BigDecimal taxRatePercent;
    public Integer lowStockThreshold;
    public Integer expiryWarningDays;
    public Boolean automaticBackup;
    public Boolean alertAlwaysSummary;
}
