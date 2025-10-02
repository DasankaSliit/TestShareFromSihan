package com.medistore.medistore.scheduler;

import com.medistore.medistore.service.AlertService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertScheduler {

    private final AlertService alertService;

    public AlertScheduler(AlertService alertService) {
        this.alertService = alertService;
    }

    // Runs every minute (for testing). Change to "0 0 9 * * *" for 09:00 daily.
    @Scheduled(cron = "0 */1 * * * *", zone = "Asia/Colombo")
    public void sendExpiryAlertsEveryMinute() {
        String email = "sihanudayaratna92@gmail.com";
        alertService.sendExpiryAlerts(email);
        alertService.sendExpiringSoonAlerts(10, email);
        alertService.sendLowStockAlerts(10, email);
        System.out.println("[SCHED] alerts executed");
    }
}

