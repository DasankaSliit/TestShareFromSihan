package com.medistore.medistore.controller;

import com.medistore.medistore.dto.PharmacyInfoDTO;
import com.medistore.medistore.dto.SettingsDTO;
import com.medistore.medistore.dto.SystemConfigDTO;
import com.medistore.medistore.service.SettingsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@PreAuthorize("hasRole('ADMIN')") // everything under /api/settings/** requires ADMIN
public class SettingsController {

    private final SettingsService service;

    public SettingsController(SettingsService service) {
        this.service = service;
    }

    // --- sanity ---
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return Map.of("ok", true, "area", "settings");
    }

    // --- combined payload (handy; also a fallback so the UI won’t 404) ---
    @GetMapping
    public SettingsDTO getAll() {
        return service.getAll();
    }

    // Accept several aliases to avoid 404s from different UIs
    @PutMapping({"", "/", "/save"})
    public SettingsDTO saveAll(@RequestBody SettingsDTO body) {
        return service.saveAll(body);
    }

    // --- Pharmacy Info ---
    @GetMapping({"/pharmacy", "/pharmacy-info"})
    public PharmacyInfoDTO getPharmacy() {
        return service.getPharmacyInfo();
    }

    @PutMapping({"/pharmacy", "/pharmacy-info"})
    public PharmacyInfoDTO savePharmacy(@RequestBody PharmacyInfoDTO body) {
        return service.savePharmacyInfo(body);
    }

    // --- System Config ---
    @GetMapping({"/system", "/system-config"})
    public SystemConfigDTO getSystem() {
        return service.getSystemConfig();
    }

    @PutMapping({"/system", "/system-config"})
    public SystemConfigDTO saveSystem(@RequestBody SystemConfigDTO body) {
        return service.saveSystemConfig(body);
    }
}
