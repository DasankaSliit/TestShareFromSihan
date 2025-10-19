package com.medistore.medistore.controller;

import com.medistore.medistore.dto.InventoryDTO;
import com.medistore.medistore.service.AlertService;
import com.medistore.medistore.service.InventoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://localhost:8080"})
public class AlertController {

    private final AlertService alertService;
    private final InventoryService inventoryService;

    @Value("${medistore.alert.expiringSoonDays:7}")
    private int expiringSoonDays;

    public AlertController(AlertService alertService, InventoryService inventoryService) {
        this.alertService = alertService;
        this.inventoryService = inventoryService;
    }

    /** Manually trigger the low-stock & expiring-soon email job. */
    @PostMapping("/emit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> emit() {
        alertService.emitAlerts();
        return Map.of("ok", true, "message", "Alerts emitted");
    }

    /** Preview items that would appear in the Low Stock email right now. */
    @GetMapping("/preview/low")
    public List<InventoryDTO> previewLow() {
        return inventoryService.list(null, null).stream()
                .filter(d -> "LOW_STOCK".equals(d.getStatus()) || "OUT_OF_STOCK".equals(d.getStatus()))
                .collect(Collectors.toList());
    }

    /** Preview items that would appear in the Expiring Soon email right now. */
    @GetMapping("/preview/expiring")
    public List<InventoryDTO> previewExpiring() {
        return inventoryService.list(null, null).stream()
                .filter(d -> "EXPIRING_SOON".equals(d.getStatus()))
                .collect(Collectors.toList());
    }

    /** Quick way to see current alert config that influences behavior. */
    @GetMapping("/config")
    public Map<String, Object> config(
            @Value("${medistore.alert.enabled:true}") boolean enabled,
            @Value("${medistore.alert.to:}") String to,
            @Value("${medistore.alert.alwaysSummary:false}") boolean alwaysSummary
    ) {
        return Map.of(
                "enabled", enabled,
                "alwaysSummary", alwaysSummary,
                "expiringSoonDays", expiringSoonDays,
                "to", to
        );
    }
}
