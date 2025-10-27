// src/main/java/com/medistore/medistore/scheduler/AlertScheduler.java
package com.medistore.medistore.scheduler;

import com.medistore.medistore.service.AlertService;
import com.medistore.medistore.service.InventoryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertScheduler {

    private final AlertService alertService;
    private final InventoryService inventoryService;

    public AlertScheduler(AlertService alertService, InventoryService inventoryService) {
        this.alertService = alertService;
        this.inventoryService = inventoryService;
    }

    /** Run every minute, at second 0. */
    @Scheduled(cron = "0 */1 * * * *")
    public void everyMinuteAlerts() {
        try { inventoryService.refreshStatuses(); } catch (Exception ignored) {}
        alertService.emitAlerts();
    }
}
