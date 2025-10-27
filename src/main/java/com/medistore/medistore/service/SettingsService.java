package com.medistore.medistore.service;

import com.medistore.medistore.dto.PharmacyInfoDTO;
import com.medistore.medistore.dto.SettingsDTO;
import com.medistore.medistore.dto.SystemConfigDTO;
import com.medistore.medistore.model.Settings;
import com.medistore.medistore.repository.SettingsRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class SettingsService {

    private final SettingsRepository repo;

    public SettingsService(SettingsRepository repo) {
        this.repo = repo;
    }

    /** Return the single settings row, creating defaults if missing. */
    @Transactional
    public Settings ensureOne() {
        return repo.findTopByOrderByIdAsc().orElseGet(() -> {
            Settings s = new Settings();
            // sensible defaults
            s.setLowStockThreshold(0);
            s.setExpiryWarningDays(7);
            s.setAutomaticBackup(false);
            s.setAlertAlwaysSummary(false);
            return repo.save(s);
        });
    }

    // -------- mapping helpers ----------
    public SettingsDTO toDto(Settings s) {
        SettingsDTO d = new SettingsDTO();
        d.pharmacyName = s.getPharmacyName();
        d.licenseNumber = s.getLicenseNumber();
        d.address = s.getAddress();
        d.phoneNumber = s.getPhoneNumber();
        d.emailAddress = s.getEmailAddress();
        d.establishedYear = s.getEstablishedYear();
        d.description = s.getDescription();

        d.timezone = s.getTimezone();
        d.language = s.getLanguage();
        d.currency = s.getCurrency();
        d.taxRatePercent = s.getTaxRatePercent();
        d.lowStockThreshold = s.getLowStockThreshold();
        d.expiryWarningDays = s.getExpiryWarningDays();
        d.automaticBackup = s.getAutomaticBackup();
        d.alertAlwaysSummary = s.getAlertAlwaysSummary();
        return d;
    }

    // -------- read --------
    @Transactional
    public SettingsDTO getAll() {
        return toDto(ensureOne());
    }

    @Transactional
    public PharmacyInfoDTO getPharmacyInfo() {
        Settings s = ensureOne();
        PharmacyInfoDTO d = new PharmacyInfoDTO();
        d.pharmacyName = s.getPharmacyName();
        d.licenseNumber = s.getLicenseNumber();
        d.address = s.getAddress();
        d.phoneNumber = s.getPhoneNumber();
        d.emailAddress = s.getEmailAddress();
        d.establishedYear = s.getEstablishedYear();
        d.description = s.getDescription();
        return d;
    }

    @Transactional
    public SystemConfigDTO getSystemConfig() {
        Settings s = ensureOne();
        SystemConfigDTO d = new SystemConfigDTO();
        d.timezone = s.getTimezone();
        d.language = s.getLanguage();
        d.currency = s.getCurrency();
        d.taxRatePercent = s.getTaxRatePercent();
        d.lowStockThreshold = s.getLowStockThreshold();
        d.expiryWarningDays = s.getExpiryWarningDays();
        d.automaticBackup = s.getAutomaticBackup();
        d.alertAlwaysSummary = s.getAlertAlwaysSummary();
        return d;
    }

    // -------- write --------
    @Transactional
    public SettingsDTO saveAll(SettingsDTO body) {
        Settings s = ensureOne();
        // pharmacy
        s.setPharmacyName(body.pharmacyName);
        s.setLicenseNumber(body.licenseNumber);
        s.setAddress(body.address);
        s.setPhoneNumber(body.phoneNumber);
        s.setEmailAddress(body.emailAddress);
        s.setEstablishedYear(body.establishedYear);
        s.setDescription(body.description);
        // system
        s.setTimezone(body.timezone);
        s.setLanguage(body.language);
        s.setCurrency(body.currency);
        s.setTaxRatePercent(body.taxRatePercent);
        s.setLowStockThreshold(body.lowStockThreshold);
        s.setExpiryWarningDays(body.expiryWarningDays);
        s.setAutomaticBackup(body.automaticBackup);
        s.setAlertAlwaysSummary(body.alertAlwaysSummary);
        repo.save(s);
        return toDto(s);
    }

    @Transactional
    public PharmacyInfoDTO savePharmacyInfo(PharmacyInfoDTO body) {
        Settings s = ensureOne();
        s.setPharmacyName(body.pharmacyName);
        s.setLicenseNumber(body.licenseNumber);
        s.setAddress(body.address);
        s.setPhoneNumber(body.phoneNumber);
        s.setEmailAddress(body.emailAddress);
        s.setEstablishedYear(body.establishedYear);
        s.setDescription(body.description);
        repo.save(s);
        return getPharmacyInfo();
    }

    @Transactional
    public SystemConfigDTO saveSystemConfig(SystemConfigDTO body) {
        Settings s = ensureOne();
        s.setTimezone(body.timezone);
        s.setLanguage(body.language);
        s.setCurrency(body.currency);
        s.setTaxRatePercent(body.taxRatePercent);
        s.setLowStockThreshold(body.lowStockThreshold);
        s.setExpiryWarningDays(body.expiryWarningDays);
        s.setAutomaticBackup(body.automaticBackup);
        s.setAlertAlwaysSummary(body.alertAlwaysSummary);
        repo.save(s);
        return getSystemConfig();
    }
}
