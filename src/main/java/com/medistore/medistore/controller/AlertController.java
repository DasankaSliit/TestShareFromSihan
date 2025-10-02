package com.medistore.medistore.controller;

import com.medistore.medistore.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    @Autowired
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping("/low-stock")
    public String sendLowStockAlert(@RequestParam(defaultValue = "10") int threshold,
                                    @RequestParam String email) {
        alertService.sendLowStockAlerts(threshold, email);
        return "Low stock alerts sent to " + email;
    }

    @PostMapping("/expired")
    public String sendExpiredAlert(@RequestParam String email) {
        alertService.sendExpiryAlerts(email);
        return "Expired medicine alerts sent to " + email;
    }
}
